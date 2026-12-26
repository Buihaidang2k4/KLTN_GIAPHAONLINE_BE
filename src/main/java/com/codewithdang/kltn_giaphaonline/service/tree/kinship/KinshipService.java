package com.codewithdang.kltn_giaphaonline.service.tree.kinship;

import com.codewithdang.kltn_giaphaonline.constants.KinshipConstants.Format;
import com.codewithdang.kltn_giaphaonline.constants.KinshipConstants.Term;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.KinshipPersonRes;
import com.codewithdang.kltn_giaphaonline.dto.response.KinshipRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.entity.PersonRelationship;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRelationshipRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Cách xưng hô theo lối miền Bắc, tính từ tổ tiên chung gần nhất. Vai trên/dưới giữa các chi xét theo thứ bậc của
 * hai người con của tổ tiên chung (con bác là anh chị dù ít tuổi hơn).
 */
@Service
@RequiredArgsConstructor
public class KinshipService {

    private final FamilyAccessGuard familyAccessGuard;
    private final FamilyCategoryRepo familyCategoryRepo;
    private final PersonRepo personRepo;
    private final PersonRelationshipRepo relationshipRepo;
    private final MinioService minioService;
    private final Messages messages;

    /** Mọi người trong dòng họ, để chọn hai người cần tra. */
    @Transactional(readOnly = true)
    public List<KinshipPersonRes> people(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        return persons(familyId).stream()
                .sorted(Comparator.comparing(Person::getGeneration, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(p -> new KinshipPersonRes(p.getPersonId(), p.getFullName(), p.getGeneration(), p.getGender(),
                        p.getBirthDate(), p.getDeathDate(), p.getLifeStatus(), p.getOriginPlace(),
                        p.getFatherId(), p.getMotherId(),
                        p.getAvatarPath() == null ? null : minioService.getPresignedUrl(p.getAvatarPath())))
                .toList();
    }

    @Transactional(readOnly = true)
    public KinshipRes lookup(Long familyId, Long fromId, Long toId) {
        familyAccessGuard.requireMember(familyId);
        List<Person> persons = persons(familyId);
        Map<Long, Person> byId = persons.stream().collect(Collectors.toMap(Person::getPersonId, Function.identity()));
        Person from = byId.get(fromId);
        Person to = byId.get(toId);
        // Người ngoài dòng họ này coi như không tồn tại
        if (from == null || to == null) throw new AppException(ErrorCode.PERSON_NOT_FOUND);

        List<long[]> marriages = relationshipRepo.findAllByPersonIdIn(byId.keySet()).stream()
                .filter(r -> r.getPartnerId() != null && !Integer.valueOf(TypeConstants.RelationType.DIVORCED)
                        .equals(r.getRelationType()))
                .filter(r -> isMarriage(r))
                .map(r -> new long[]{r.getPersonId(), r.getPartnerId()})
                .toList();
        Graph graph = new Graph(persons, marriages);

        return new KinshipRes(from.getFullName(), to.getFullName(), term(graph, fromId, toId),
                term(graph, toId, fromId), commonAncestor(graph, fromId, toId));
    }

    /** {@code fromId} gọi {@code toId} là gì; {@code null} nếu không xác định được quan hệ. */
    private String term(Graph graph, Long fromId, Long toId) {
        if (fromId.equals(toId)) return messages.get(Term.SELF);
        Kin blood = bloodKin(graph, fromId, toId);
        if (blood != null) return text(blood);

        Person to = graph.people.get(toId);
        if (graph.spousesOf(fromId).contains(toId)) {
            return messages.get(isFemale(to) ? Term.WIFE : Term.HUSBAND);
        }
        // Người được gọi là dâu/rể: suy từ cách gọi người ruột thịt mà họ lấy
        for (Long relative : graph.spousesOf(toId)) {
            Kin kin = bloodKin(graph, fromId, relative);
            if (kin != null) return marriedInto(kin, to);
        }
        // Người gọi là dâu/rể: gọi theo vợ hoặc chồng
        for (Long partner : graph.spousesOf(fromId)) {
            Kin kin = bloodKin(graph, partner, toId);
            if (kin == null) continue;
            boolean viaWife = isFemale(graph.people.get(partner));
            boolean parent = kin.key().equals(Term.FATHER) || kin.key().equals(Term.MOTHER);
            String format = parent
                    ? (viaWife ? Format.WIFE_PARENT : Format.HUSBAND_PARENT)
                    : (viaWife ? Format.VIA_WIFE : Format.VIA_HUSBAND);
            return messages.get(format, text(kin));
        }
        return null;
    }

    /** Tên tổ tiên chung gần nhất, {@code null} nếu không cùng huyết thống. */
    private String commonAncestor(Graph graph, Long a, Long b) {
        Lines lines = lines(graph, a, b);
        return lines == null ? null : graph.people.get(lines.up().getLast()).getFullName();
    }

    private Lines lines(Graph graph, Long a, Long b) {
        Map<Long, List<Long>> ofA = ancestors(graph, a);
        Lines best = null;
        for (var entry : ancestors(graph, b).entrySet()) {
            List<Long> path = ofA.get(entry.getKey());
            if (path != null && (best == null
                    || path.size() + entry.getValue().size() < best.up().size() + best.down().size())) {
                best = new Lines(path, entry.getValue());
            }
        }
        return best;
    }

    /** Mỗi tổ tiên (kể cả chính mình) kèm đường đi ngắn nhất tới đó. */
    private Map<Long, List<Long>> ancestors(Graph graph, Long id) {
        Map<Long, List<Long>> paths = new LinkedHashMap<>();
        if (!graph.people.containsKey(id)) return paths;
        paths.put(id, List.of(id));
        Deque<Long> queue = new ArrayDeque<>(List.of(id));
        while (!queue.isEmpty()) {
            Person current = graph.people.get(queue.poll());
            for (Long parent : Arrays.asList(current.getFatherId(), current.getMotherId())) {
                if (parent == null || !graph.people.containsKey(parent) || paths.containsKey(parent)) continue;
                List<Long> path = new ArrayList<>(paths.get(current.getPersonId()));
                path.add(parent);
                paths.put(parent, path);
                queue.add(parent);
            }
        }
        return paths;
    }

    private Kin bloodKin(Graph graph, Long fromId, Long toId) {
        Lines lines = lines(graph, fromId, toId);
        if (lines == null) return null;

        boolean female = isFemale(graph.people.get(toId));
        int up = lines.up().size() - 1;
        int down = lines.down().size() - 1;

        if (down == 0) return ancestorKin(graph, lines, up, female);
        if (up == 0) return descendantKin(graph, lines, down, female);

        Boolean elder = isElder(graph.people.get(lines.down().get(down - 1)), graph.people.get(lines.up().get(up - 1)));
        int above = up - down;
        if (above == 0) return sameGenerationKin(elder, female, up > 1);
        if (above == 1) {
            boolean paternal = !isFemale(graph.people.get(lines.up().get(1)));
            return new Kin(parentSiblingKey(elder, paternal, female), down > 1);
        }
        if (above >= 2) {
            String key = switch (above) {
                case 2 -> female ? Term.GRANDMOTHER : Term.GRANDFATHER;
                case 3 -> female ? Term.GREAT_GRANDMOTHER : Term.GREAT_GRANDFATHER;
                default -> female ? Term.SECOND_GREAT_GRANDMOTHER : Term.SECOND_GREAT_GRANDFATHER;
            };
            return new Kin(key, true);
        }
        String key = switch (-above) {
            case 1, 2 -> Term.GRANDCHILD;
            case 3 -> Term.GREAT_GRANDCHILD;
            default -> Term.SECOND_GREAT_GRANDCHILD;
        };
        return new Kin(key, up > 1);
    }

    /** Người được gọi là cha mẹ, ông bà, tổ tiên trực hệ. */
    private Kin ancestorKin(Graph graph, Lines lines, int up, boolean female) {
        if (up == 1) return new Kin(female ? Term.MOTHER : Term.FATHER, false);
        boolean maternal = isFemale(graph.people.get(lines.up().get(1)));
        String key = switch (up) {
            case 2 -> maternal
                    ? (female ? Term.MATERNAL_GRANDMOTHER : Term.MATERNAL_GRANDFATHER)
                    : (female ? Term.PATERNAL_GRANDMOTHER : Term.PATERNAL_GRANDFATHER);
            case 3 -> maternal
                    ? (female ? Term.MATERNAL_GREAT_GRANDMOTHER : Term.MATERNAL_GREAT_GRANDFATHER)
                    : (female ? Term.PATERNAL_GREAT_GRANDMOTHER : Term.PATERNAL_GREAT_GRANDFATHER);
            case 4 -> maternal
                    ? (female ? Term.MATERNAL_SECOND_GREAT_GRANDMOTHER : Term.MATERNAL_SECOND_GREAT_GRANDFATHER)
                    : (female ? Term.PATERNAL_SECOND_GREAT_GRANDMOTHER : Term.PATERNAL_SECOND_GREAT_GRANDFATHER);
            default -> null;
        };
        return key == null ? new Kin(Term.ANCESTOR_GENERATION, false, up) : new Kin(key, false);
    }

    /** Người được gọi là con cháu trực hệ. */
    private Kin descendantKin(Graph graph, Lines lines, int down, boolean female) {
        return switch (down) {
            case 1 -> new Kin(female ? Term.DAUGHTER : Term.SON, false);
            case 2 -> new Kin(isFemale(graph.people.get(lines.down().get(1)))
                    ? Term.MATERNAL_GRANDCHILD : Term.PATERNAL_GRANDCHILD, false);
            case 3 -> new Kin(Term.GREAT_GRANDCHILD, false);
            case 4 -> new Kin(Term.SECOND_GREAT_GRANDCHILD, false);
            default -> new Kin(Term.DESCENDANT_GENERATION, false, down);
        };
    }

    /** Anh chị em ruột hoặc họ; {@code elder == null} khi không biết thứ bậc. */
    private Kin sameGenerationKin(Boolean elder, boolean female, boolean cousin) {
        if (elder == null) return new Kin(Term.SIBLING, cousin);
        String key;
        if (cousin) {
            key = elder ? (female ? Term.ELDER_FEMALE : Term.ELDER_MALE) : Term.YOUNGER;
        } else if (elder) {
            key = female ? Term.OLDER_SISTER : Term.OLDER_BROTHER;
        } else {
            key = female ? Term.YOUNGER_SISTER : Term.YOUNGER_BROTHER;
        }
        return new Kin(key, cousin);
    }

    /** Anh chị em của cha mẹ: bác nếu vai trên, còn lại phân theo bên nội/ngoại và giới tính. */
    private String parentSiblingKey(Boolean elder, boolean paternal, boolean female) {
        if (Boolean.TRUE.equals(elder)) return Term.SENIOR;
        boolean unknown = elder == null;
        if (paternal) {
            if (female) return unknown ? Term.SENIOR_OR_PATERNAL_AUNT : Term.PATERNAL_AUNT;
            return unknown ? Term.SENIOR_OR_PATERNAL_UNCLE : Term.PATERNAL_UNCLE;
        }
        if (female) return unknown ? Term.SENIOR_OR_MATERNAL_AUNT : Term.MATERNAL_AUNT;
        return unknown ? Term.SENIOR_OR_MATERNAL_UNCLE : Term.MATERNAL_UNCLE;
    }

    /** Cách gọi vợ/chồng của một người mà mình gọi là {@code kin}. */
    private String marriedInto(Kin kin, Person to) {
        boolean female = isFemale(to);
        String key = switch (kin.key()) {
            case Term.FATHER -> Term.STEPMOTHER;
            case Term.MOTHER -> Term.STEPFATHER;
            case Term.SON -> Term.DAUGHTER_IN_LAW;
            case Term.DAUGHTER -> Term.SON_IN_LAW;
            case Term.OLDER_BROTHER, Term.ELDER_MALE -> Term.ELDER_SISTER_IN_LAW;
            case Term.OLDER_SISTER, Term.ELDER_FEMALE -> Term.ELDER_BROTHER_IN_LAW;
            case Term.YOUNGER_BROTHER, Term.YOUNGER_SISTER, Term.YOUNGER ->
                    female ? Term.YOUNGER_SISTER_IN_LAW : Term.YOUNGER_BROTHER_IN_LAW;
            case Term.SENIOR -> female ? Term.SENIOR_WIFE : Term.SENIOR_HUSBAND;
            case Term.PATERNAL_UNCLE -> Term.PATERNAL_UNCLE_WIFE;
            case Term.MATERNAL_UNCLE -> Term.MATERNAL_UNCLE_WIFE;
            case Term.PATERNAL_AUNT, Term.MATERNAL_AUNT -> Term.PATERNAL_UNCLE;
            case Term.GRANDFATHER -> Term.GRANDMOTHER;
            case Term.GRANDMOTHER -> Term.GRANDFATHER;
            case Term.PATERNAL_GRANDFATHER -> Term.PATERNAL_GRANDMOTHER;
            case Term.PATERNAL_GRANDMOTHER -> Term.PATERNAL_GRANDFATHER;
            case Term.MATERNAL_GRANDFATHER -> Term.MATERNAL_GRANDMOTHER;
            case Term.MATERNAL_GRANDMOTHER -> Term.MATERNAL_GRANDFATHER;
            default -> null;
        };
        if (key != null) return text(new Kin(key, kin.cousin()));

        String base = text(new Kin(kin.key(), false, kin.generation()));
        boolean grandchild = kin.key().equals(Term.GRANDCHILD) || kin.key().equals(Term.GREAT_GRANDCHILD)
                || kin.key().equals(Term.PATERNAL_GRANDCHILD) || kin.key().equals(Term.MATERNAL_GRANDCHILD);
        String format = grandchild
                ? (female ? Format.GRANDCHILD_WIFE : Format.GRANDCHILD_HUSBAND)
                : (female ? Format.WIFE_OF : Format.HUSBAND_OF);
        String word = messages.get(format, base);
        return kin.cousin() ? messages.get(Format.COUSIN, word) : word;
    }

    private String text(Kin kin) {
        String word = kin.generation() == 0 ? messages.get(kin.key()) : messages.get(kin.key(), kin.generation());
        return kin.cousin() ? messages.get(Format.COUSIN, word) : word;
    }

    /** Thứ bậc trong cùng một nhà: theo thứ tự sinh, không có thì theo ngày sinh. */
    private static Boolean isElder(Person a, Person b) {
        if (a.getBirthOrder() != null && b.getBirthOrder() != null && !a.getBirthOrder().equals(b.getBirthOrder())) {
            return a.getBirthOrder() < b.getBirthOrder();
        }
        if (a.getBirthDate() != null && b.getBirthDate() != null && !a.getBirthDate().equals(b.getBirthDate())) {
            return a.getBirthDate().isBefore(b.getBirthDate());
        }
        return null;
    }

    private static boolean isFemale(Person person) {
        return Integer.valueOf(TypeConstants.Gender.FEMALE).equals(person.getGender());
    }

    private static boolean isMarriage(PersonRelationship relationship) {
        Integer type = relationship.getRelationType();
        return type == null || type == TypeConstants.RelationType.SPOUSE
                || type == TypeConstants.RelationType.CONCUBINE;
    }

    private List<Person> persons(Long familyId) {
        List<Long> categoryIds = Lookups.idsOf(familyCategoryRepo.findAllByFamilyId(familyId),
                FamilyCategory::getFamilyCategoryId);
        return categoryIds.isEmpty() ? List.of() : personRepo.findAllByFamilyCategoryIdIn(categoryIds);
    }

    /** Đường đi từ mỗi người lên tổ tiên chung, người đầu tiên là chính họ. */
    private record Lines(List<Long> up, List<Long> down) {
    }

    /** Một quan hệ trước khi đổi thành chữ; {@code generation} chỉ dùng cho "đời thứ n". */
    private record Kin(String key, boolean cousin, int generation) {
        Kin(String key, boolean cousin) {
            this(key, cousin, 0);
        }
    }

    /** Người và quan hệ vợ chồng của một dòng họ trong một lượt tra. */
    private static final class Graph {
        private final Map<Long, Person> people = new HashMap<>();
        private final Map<Long, Set<Long>> spouses = new HashMap<>();

        /** Cha mẹ của cùng một người con cũng được tính là một cặp. */
        Graph(List<Person> persons, List<long[]> marriages) {
            persons.forEach(person -> people.put(person.getPersonId(), person));
            marriages.forEach(pair -> marry(pair[0], pair[1]));
            persons.stream()
                    .filter(person -> person.getFatherId() != null && person.getMotherId() != null)
                    .forEach(person -> marry(person.getFatherId(), person.getMotherId()));
        }

        Set<Long> spousesOf(Long id) {
            return spouses.getOrDefault(id, Set.of());
        }

        private void marry(Long a, Long b) {
            if (!people.containsKey(a) || !people.containsKey(b)) return;
            spouses.computeIfAbsent(a, key -> new LinkedHashSet<>()).add(b);
            spouses.computeIfAbsent(b, key -> new LinkedHashSet<>()).add(a);
        }
    }
}
