package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.ImportPersonReq;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.entity.PersonRelationship;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRelationshipRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/** Sắp thứ con và nhập hàng loạt người từ bảng tính. */
@Service
@RequiredArgsConstructor
public class TreeEditService {
    private static final int MAX_IMPORT = 500;

    private final TreeExtraAccess access;
    private final PersonRepo personRepo;
    private final PersonRelationshipRepo relationshipRepo;
    private final FamilyCategoryRepo categoryRepo;
    private final SubscriptionQuotaGuard quotaGuard;

    @Transactional
    public void orderChildren(Long parentId, List<Long> childIds) {
        TreeExtraAccess.Ctx ctx = access.member(parentId);
        access.require(ctx.category(), PermissionConstants.NODE_WRITE);
        long order = 1;
        for (Long childId : childIds) {
            Person child = personRepo.findById(childId)
                    .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
            if (!parentId.equals(child.getFatherId()) && !parentId.equals(child.getMotherId())) {
                throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
            }
            child.setBirthOrder(order++);
            personRepo.save(child);
        }
    }

    @Transactional
    public int importPeople(Long categoryId, List<ImportPersonReq> rows) {
        FamilyCategory category = access.category(categoryId);
        Long actorId = access.require(category, PermissionConstants.NODE_WRITE).getAccountId();
        if (rows == null || rows.isEmpty() || rows.size() > MAX_IMPORT) throw new AppException(ErrorCode.IMPORT_INVALID);
        quotaGuard.requirePersonSlots(category.getFamilyId(), rows.size());

        Map<String, ImportPersonReq> byRef = new LinkedHashMap<>();
        for (ImportPersonReq row : rows) {
            if (byRef.put(row.ref().trim(), row) != null) {
                throw new AppException(ErrorCode.IMPORT_INVALID);
            }
        }
        for (ImportPersonReq row : rows) {
            for (String ref : Arrays.asList(row.fatherRef(), row.motherRef(), row.spouseRef())) {
                if (!blank(ref) && !byRef.containsKey(ref.trim())) throw new AppException(ErrorCode.IMPORT_INVALID);
            }
        }

        Map<String, Person> saved = new HashMap<>();
        for (ImportPersonReq row : rows) {
            Person p = new Person();
            p.setFamilyCategoryId(categoryId);
            p.setCreatedByAccountId(actorId);
            p.setFullName(row.fullName().trim());
            p.setGender(row.gender() == null ? TypeConstants.Gender.OTHER : row.gender());
            p.setBirthDate(row.birthDate());
            p.setDeathDate(row.deathDate());
            p.setLifeStatus(row.deathDate() != null ? StatusConstants.Life.DECEASED : StatusConstants.Life.ALIVE);
            saved.put(row.ref().trim(), personRepo.save(p));
        }

        Map<String, Long> generations = generations(byRef);
        Set<String> couples = new HashSet<>();
        for (ImportPersonReq row : rows) {
            Person p = saved.get(row.ref().trim());
            Person father = blank(row.fatherRef()) ? null : saved.get(row.fatherRef().trim());
            Person mother = blank(row.motherRef()) ? null : saved.get(row.motherRef().trim());
            p.setFatherId(father == null ? null : father.getPersonId());
            p.setMotherId(mother == null ? null : mother.getPersonId());
            p.setGeneration(generations.get(row.ref().trim()));
            personRepo.save(p);
            if (father != null && mother != null) link(couples, father, mother);
            if (!blank(row.spouseRef())) link(couples, p, saved.get(row.spouseRef().trim()));
        }

        category.setTotalPerson((category.getTotalPerson() == null ? 0L : category.getTotalPerson()) + rows.size());
        categoryRepo.save(category);
        return rows.size();
    }

    /** Con bằng đời cha mẹ cộng một, vợ/chồng ngang đời nhau; lặp tới khi ổn định, có vòng lặp thì từ chối. */
    private Map<String, Long> generations(Map<String, ImportPersonReq> rows) {
        Map<String, Long> result = new HashMap<>();
        rows.keySet().forEach(ref -> result.put(ref, 0L));
        for (int pass = 0; pass <= rows.size() * 2; pass++) {
            boolean changed = false;
            for (Map.Entry<String, ImportPersonReq> entry : rows.entrySet()) {
                ImportPersonReq row = entry.getValue();
                for (String parent : Arrays.asList(row.fatherRef(), row.motherRef())) {
                    if (!blank(parent) && result.get(entry.getKey()) < result.get(parent.trim()) + 1) {
                        result.put(entry.getKey(), result.get(parent.trim()) + 1);
                        changed = true;
                    }
                }
                if (!blank(row.spouseRef())) {
                    long level = Math.max(result.get(entry.getKey()), result.get(row.spouseRef().trim()));
                    changed |= !Long.valueOf(level).equals(result.put(entry.getKey(), level));
                    changed |= !Long.valueOf(level).equals(result.put(row.spouseRef().trim(), level));
                }
            }
            if (!changed) return result;
        }
        throw new AppException(ErrorCode.IMPORT_INVALID);
    }

    private void link(Set<String> couples, Person first, Person second) {
        if (first == second) throw new AppException(ErrorCode.IMPORT_INVALID);
        String key = Math.min(first.getPersonId(), second.getPersonId()) + ":" + Math.max(first.getPersonId(), second.getPersonId());
        if (!couples.add(key)) return;
        relationshipRepo.save(PersonRelationship.builder()
                .personId(first.getPersonId())
                .partnerId(second.getPersonId())
                .relationType(TypeConstants.RelationType.SPOUSE)
                .isPrimary(true)
                .build());
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
