package com.codewithdang.kltn_giaphaonline.service.tree.person;

import com.codewithdang.kltn_giaphaonline.service.treeextra.PersonTrashService;
import java.util.ArrayList;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.service.tree.support.PersonFamilyResolver;
import com.codewithdang.kltn_giaphaonline.repository.query.FamilyTreeQueryMapper;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.request.ChildrenReq;
import com.codewithdang.kltn_giaphaonline.dto.request.PersonReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PersonRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.entity.PersonRelationship;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PersonMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRelationshipRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.repository.query.TreePersonRow;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.service.tree.support.FamilyTreeNodeFactory;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Nghiệp vụ người trên cây gia phả. Mọi thao tác đều kiểm tra quyền trên dòng họ chứa người đó.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PersonServiceImpl implements PersonService {
    PersonFamilyResolver familyResolver;
    FamilyTreeQueryMapper familyTreeQueryMapper;

    PersonRepo personRepo;
    PersonRelationshipRepo relationshipRepo;
    FamilyCategoryRepo familyCategoryRepo;
    PersonMapper personMapper;
    MinioService minioService;
    AuditLogService auditLogService;
    FamilyAccessGuard familyAccessGuard;
    SubscriptionQuotaGuard quotaGuard;
    FamilyTreeNodeFactory nodeFactory;
    PersonTrashService trashService;

    @Override
    @Transactional
    public PersonRes createPerson(Long categoryId, PersonReq req) {
        FamilyCategory category = familyCategoryRepo.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED));
        Long actorId = requireNewPersonSlot(category);

        Person person = buildPerson(req, category, actorId);
        person.setGeneration(0L);
        Person saved = saveNewPerson(person, category);

        writeAuditLog(AuditConstants.Action.NODE_CREATE, actorId, saved, category, "create");
        return toRes(saved);
    }

    /**
     * Cập nhật thông tin một người. Chỉ ghi đè các trường được gửi lên; đổi mẹ thì tính lại đời.
     */
    @Override
    @Transactional
    public PersonRes updatePerson(Long personId, PersonReq req) {
        Person person = getPerson(personId);
        Long actorId = requirePermission(person, PermissionConstants.NODE_WRITE);

        if (req.getMotherId() != null) {
            Person mother = getPerson(req.getMotherId());
            requireValidParent(person, mother);
            person.setMotherId(mother.getPersonId());
            if (mother.getGeneration() != null) person.setGeneration(mother.getGeneration() + 1);
        }
        replaceAvatar(person, req.getAvatar());
        applyProfile(person, req);
        person = personRepo.save(person);

        writeAuditLog(AuditConstants.Action.NODE_UPDATE, actorId, person, findCategory(person), "update");
        return toRes(person);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonRes getPersonById(Long personId) {
        Person person = getPerson(personId);
        familyAccessGuard.requireMember(familyResolver.familyIdOf(person));
        return toRes(person);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonRes getPersonByFamilyCategoryId(Long familyCategoryId) {
        FamilyCategory category = familyCategoryRepo.findById(familyCategoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED));
        familyAccessGuard.requireMember(category.getFamilyId());
        return personRepo.findAllByFamilyCategoryId(familyCategoryId).stream()
                .filter(p -> p.getFatherId() == null && p.getMotherId() == null)
                .findFirst()
                .map(this::toRes)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
    }

    /**
     * Thêm một đời tổ phía trên người hiện tại. Người mới có số đời nhỏ hơn đời thấp nhất của nhánh,
     * đồng thời độ lệch đời của nhánh tăng 1 để số đời hiển thị vẫn bắt đầu từ 1.
     */
    @Override
    @Transactional
    public FamilyTreeNodeRes addRoot(Long personId, PersonReq req) {
        Person current = getPerson(personId);
        if (current.getFatherId() != null) {
            throw new AppException(ErrorCode.PERSON_ALREADY_HAS_FATHER);
        }
        FamilyCategory category = findCategory(current);
        Long actorId = requireNewPersonSlot(category);

        long minGeneration = personRepo.findAllByFamilyCategoryId(category.getFamilyCategoryId())
                .stream()
                .map(Person::getGeneration)
                .filter(Objects::nonNull)
                .min(Long::compareTo)
                .orElse(1L);

        Person root = buildPerson(req, category, actorId);
        root.setGeneration(minGeneration - 1);
        root = saveNewPerson(root, category);

        current.setFatherId(root.getPersonId());
        personRepo.save(current);

        category.setGenerationOffset(offsetOf(category) + 1);
        familyCategoryRepo.save(category);

        writeAuditLog(AuditConstants.Action.NODE_CREATE, actorId, root, category, "root");
        return toNode(root, List.of(), true, category);
    }

    /** Thêm vợ/chồng: cùng đời, giới tính ngược lại, đồng thời tạo quan hệ SPOUSE. */
    @Override
    @Transactional
    public FamilyTreeNodeRes addPartner(Long personId, PersonReq req) {
        Person current = getPerson(personId);
        FamilyCategory category = findCategory(current);
        Long actorId = requireNewPersonSlot(category);

        Person partner = buildPerson(req, category, actorId);
        if (current.getGender() == TypeConstants.Gender.MALE) partner.setGender(TypeConstants.Gender.FEMALE);
        else if (current.getGender() == TypeConstants.Gender.FEMALE) partner.setGender(TypeConstants.Gender.MALE);
        partner.setGeneration(current.getGeneration());
        partner = saveNewPerson(partner, category);

        relationshipRepo.save(PersonRelationship.builder()
                .personId(current.getPersonId())
                .partnerId(partner.getPersonId())
                .relationType(req.getRelationType() != null ? req.getRelationType() : TypeConstants.RelationType.SPOUSE)
                .isPrimary(true)
                .build());

        writeAuditLog(AuditConstants.Action.NODE_RELATION_CHANGE, actorId, partner, category, "partner");
        return toNode(partner, List.of(personId), false, category);
    }

    /** Thêm con: xác định cha/mẹ theo giới tính người hiện tại, người còn lại là {@code partnerId}. */
    @Override
    @Transactional
    public FamilyTreeNodeRes addChild(Long personId, PersonReq req) {
        Person current = getPerson(personId);
        FamilyCategory category = findCategory(current);
        Long actorId = requireNewPersonSlot(category);

        Person partner = null;
        if (req.getPartnerId() != null) {
            partner = getPerson(req.getPartnerId());
            requireSameFamily(current, partner);
        }

        Person child = buildPerson(req, category, actorId);
        if (current.getGeneration() != null) {
            child.setGeneration(current.getGeneration() + 1);
        }
        boolean currentIsFather = current.getGender() == TypeConstants.Gender.MALE;
        Long partnerId = partner != null ? partner.getPersonId() : null;
        child.setFatherId(currentIsFather ? current.getPersonId() : partnerId);
        child.setMotherId(currentIsFather ? partnerId : current.getPersonId());
        child = saveNewPerson(child, category);

        writeAuditLog(AuditConstants.Action.NODE_CREATE, actorId, child, category, "child");
        return toNode(child, List.of(), true, category);
    }

    @Override
    @Transactional
    public List<Long> addChildren(Long personId, ChildrenReq req) {
        Person current = getPerson(personId);
        FamilyCategory category = findCategory(current);
        if (category == null) {
            throw new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED);
        }
        Long familyId = category.getFamilyId();
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.NODE_WRITE).getAccountId();
        quotaGuard.requirePersonSlots(familyId, req.children().size());

        Person partner = null;
        if (req.partnerId() != null) {
            partner = getPerson(req.partnerId());
            requireSameFamily(current, partner);
        }
        boolean currentIsFather = current.getGender() == TypeConstants.Gender.MALE;
        Long partnerId = partner != null ? partner.getPersonId() : null;

        List<Long> created = new ArrayList<>();
        for (ChildrenReq.Child item : req.children()) {
            Person child = buildPerson(PersonReq.builder()
                    .fullName(item.fullName().trim())
                    .gender(item.gender())
                    .birthDate(item.birthDate())
                    .birthOrder(item.birthOrder())
                    .lifeStatus(item.lifeStatus())
                    .childType(item.childType())
                    .build(), category, actorId);
            if (current.getGeneration() != null) {
                child.setGeneration(current.getGeneration() + 1);
            }
            child.setFatherId(currentIsFather ? current.getPersonId() : partnerId);
            child.setMotherId(currentIsFather ? partnerId : current.getPersonId());
            child = saveNewPerson(child, category);
            writeAuditLog(AuditConstants.Action.NODE_CREATE, actorId, child, category, "child");
            created.add(child.getPersonId());
        }
        return created;
    }

    @Override
    @Transactional
    public void deletePerson(Long personId) {
        Person person = getPerson(personId);
        Long actorId = requirePermission(person, PermissionConstants.NODE_DELETE);

        if (personRepo.existsByFatherId(personId) || personRepo.existsByMotherId(personId)) {
            throw new AppException(ErrorCode.PERSON_HAS_CHILDREN_CANNOT_DELETE);
        }

        FamilyCategory category = findCategory(person);
        // Ảnh được giữ lại cùng bản chụp trong thùng rác, chỉ xoá khi quá hạn khôi phục
        trashService.capture(personId, person.getFullName(), person.getFamilyCategoryId(), actorId);

        // Không còn khoá ngoại nên phải tự gỡ mọi chỗ đang giữ id của người này
        relationshipRepo.deleteAllByPersonIds(List.of(personId));
        personRepo.detachRootPerson(List.of(personId));
        personRepo.delete(person);
        changeTotalPerson(category, -1);
        writeAuditLog(AuditConstants.Action.NODE_DELETE, actorId, person, category, "delete");
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonRes> getPartners(Long personId) {
        return findPartners(personId).stream().map(this::toRes).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonRes> getMothersByFatherId(Long fatherId) {
        return findPartners(fatherId).stream()
                .filter(p -> p.getGender() == TypeConstants.Gender.FEMALE)
                .distinct()
                .map(this::toRes)
                .toList();
    }

    // ==================== helpers ====================

    private Person getPerson(Long personId) {
        return personRepo.findById(personId)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
    }

    private PersonRes toRes(Person person) {
        PersonRes res = personMapper.toRes(person);
        if (person.getAvatarPath() != null) {
            res.setAvatarUrl(minioService.getPresignedUrl(person.getAvatarPath()));
        }
        return res;
    }

    /** Nhánh chứa người này, {@code null} nếu dữ liệu không gắn nhánh. */
    private FamilyCategory findCategory(Person person) {
        if (person.getFamilyCategoryId() == null) return null;
        return familyCategoryRepo.findById(person.getFamilyCategoryId()).orElse(null);
    }

    private Long requirePermission(Person person, String permission) {
        return familyAccessGuard.require(familyResolver.familyIdOf(person), permission).getAccountId();
    }

    /** Kiểm tra quyền thêm người và giới hạn số người của gói dịch vụ. */
    private Long requireNewPersonSlot(FamilyCategory category) {
        if (category == null) {
            throw new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED);
        }
        Long familyId = category.getFamilyId();
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.NODE_WRITE).getAccountId();
        quotaGuard.requirePersonSlot(familyId);
        return actorId;
    }

    private void requireSameFamily(Person first, Person second) {
        if (!familyResolver.familyIdOf(first).equals(familyResolver.familyIdOf(second))) {
            throw new AppException(ErrorCode.INVALID_PARENT);
        }
    }

    /** Cha/mẹ phải cùng dòng họ và không được là chính người đó hay con cháu của họ. */
    private void requireValidParent(Person child, Person parent) {
        requireSameFamily(child, parent);
        if (familyTreeQueryMapper.isSelfOrAncestor(parent.getPersonId(), child.getPersonId())) {
            throw new AppException(ErrorCode.INVALID_PARENT);
        }
    }

    private Person buildPerson(PersonReq req, FamilyCategory category, Long createdByAccountId) {
        Person person = personMapper.toEntity(req);
        person.setFamilyCategoryId(category.getFamilyCategoryId());
        person.setCreatedByAccountId(createdByAccountId);
        person.setFatherId(null);
        person.setMotherId(null);
        replaceAvatar(person, req.getAvatar());
        return person;
    }

    private Person saveNewPerson(Person person, FamilyCategory category) {
        if (person.getFullName() == null || person.getFullName().isBlank()) {
            throw new AppException(ErrorCode.PERSON_NAME_REQUIRED);
        }
        // Hai cột này bắt buộc trong DB; điền giá trị hợp lý khi client không gửi
        if (person.getGender() == null) person.setGender(TypeConstants.Gender.OTHER);
        if (person.getLifeStatus() == null) {
            person.setLifeStatus(person.getDeathDate() != null ? StatusConstants.Life.DECEASED : StatusConstants.Life.ALIVE);
        }
        Person saved = personRepo.save(person);
        changeTotalPerson(category, 1);
        return saved;
    }

    /** Upload ảnh mới trước, ảnh cũ chỉ bị xoá khi transaction đã commit. */
    private void replaceAvatar(Person person, MultipartFile avatar) {
        if (avatar == null || avatar.isEmpty()) return;
        String oldPath = person.getAvatarPath();
        person.setAvatarPath(minioService.uploadImage(avatar, ConstantUtils.Avatar));
        if (oldPath != null) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(oldPath));
        }
    }

    private void applyProfile(Person person, PersonReq req) {
        if (req.getFullName() != null) person.setFullName(req.getFullName());
        if (req.getGender() != null) person.setGender(req.getGender());
        if (req.getPhoneNumber() != null) person.setPhoneNumber(req.getPhoneNumber());
        if (req.getBirthDate() != null) person.setBirthDate(req.getBirthDate());
        if (req.getDeathDate() != null) person.setDeathDate(req.getDeathDate());
        if (req.getOriginPlace() != null) person.setOriginPlace(req.getOriginPlace());
        if (req.getPlaceOfResidence() != null) person.setPlaceOfResidence(req.getPlaceOfResidence());
        if (req.getGraveLocation() != null) person.setGraveLocation(req.getGraveLocation());
        if (req.getLifeStatus() != null) person.setLifeStatus(req.getLifeStatus());
        if (req.getBiography() != null) person.setBiography(req.getBiography());
        if (req.getSlug() != null) person.setSlug(req.getSlug());
        if (req.getBirthOrder() != null) person.setBirthOrder(req.getBirthOrder());
        if (req.getChildType() != null) person.setChildType(req.getChildType());
    }

    private List<Person> findPartners(Long personId) {
        familyAccessGuard.requireMember(familyResolver.familyIdOf(getPerson(personId)));
        List<Long> partnerIds = relationshipRepo.findAllByPersonId(personId).stream()
                .map(rel -> rel.getPersonId().equals(personId) ? rel.getPartnerId() : rel.getPersonId())
                .toList();
        // Nạp một lượt rồi trả đúng thứ tự quan hệ (vợ/chồng chính đứng trước)
        Map<Long, Person> partners = Lookups.byId(personRepo, partnerIds, id -> id, Person::getPersonId);
        return partnerIds.stream()
                .map(partners::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private void changeTotalPerson(FamilyCategory category, long delta) {
        if (category == null) return;
        long current = category.getTotalPerson() == null ? 0L : category.getTotalPerson();
        category.setTotalPerson(Math.max(0L, current + delta));
        familyCategoryRepo.save(category);
    }

    private long offsetOf(FamilyCategory category) {
        return category.getGenerationOffset() != null ? category.getGenerationOffset() : 1L;
    }

    private FamilyTreeNodeRes toNode(Person person, List<Long> partnerIds, boolean inFamily, FamilyCategory category) {
        Person father = person.getFatherId() != null ? getPerson(person.getFatherId()) : null;
        Person mother = person.getMotherId() != null ? getPerson(person.getMotherId()) : null;
        TreePersonRow row = TreePersonRow.from(person, father, mother, inFamily);
        return nodeFactory.toNode(row, partnerIds, List.of(), offsetOf(category));
    }

    private void writeAuditLog(String action, Long actorId, Person person, FamilyCategory category, String type) {
        auditLogService.log(CreateAuditLogReq.builder()
                .auditAction(action)
                .actorAccountId(actorId)
                .entityType(AuditConstants.EntityType.PERSON)
                .familyId(category != null ? category.getFamilyId() : null)
                .newData(Map.of("fullName", String.valueOf(person.getFullName()), "type", type))
                .entityId(String.valueOf(person.getPersonId()))
                .build());
    }
}
