package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.dto.response.TrashItemRes;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import org.springframework.scheduling.annotation.Scheduled;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.entity.DeletedPerson;
import com.codewithdang.kltn_giaphaonline.repository.DeletedPersonRepo;

/** Thùng rác thành viên: chụp dòng dữ liệu trước khi xoá để khôi phục lại đúng như cũ. */
@Service
@RequiredArgsConstructor
public class PersonTrashService {
    private static final Duration KEEP = Duration.ofDays(30);

    private final DeletedPersonRepo trashRepo;
    private final JdbcTemplate jdbc;
    private final TreeExtraAccess access;
    private final FamilyCategoryRepo categoryRepo;
    private final SubscriptionQuotaGuard quotaGuard;
    private final TreeExtraCleaner cleaner;

    /** Gọi trong cùng transaction với thao tác xoá, trước khi xoá. */
    public void capture(Long personId, String fullName, Long categoryId, Long actorId) {
        DeletedPerson item = new DeletedPerson();
        item.setPersonId(personId);
        item.setFullName(fullName);
        item.setFamilyCategoryId(categoryId);
        item.setDeletedBy(actorId);
        item.setPersonJson(jdbc.queryForObject(
                "SELECT row_to_json(p)::text FROM persons p WHERE p.person_id = ?", String.class, personId));
        item.setRelationsJson(jdbc.queryForObject(
                "SELECT COALESCE(json_agg(r), '[]')::text FROM person_relationships r WHERE r.person_id = ? OR r.partner_id = ?",
                String.class, personId, personId));
        trashRepo.save(item);
    }

    @Transactional(readOnly = true)
    public List<TrashItemRes> list(Long categoryId) {
        access.require(access.category(categoryId), PermissionConstants.NODE_DELETE);
        return trashRepo.findAllByFamilyCategoryIdOrderByCreatedAtDesc(categoryId).stream()
                .map(i -> new TrashItemRes(i.getId(), i.getPersonId(), i.getFullName(), i.getCreatedAt(), i.getCreatedAt().plus(KEEP)))
                .toList();
    }

    @Transactional
    public Long restore(Long trashId) {
        DeletedPerson item = trashRepo.findById(trashId)
                .orElseThrow(() -> new AppException(ErrorCode.TRASH_NOT_FOUND));
        FamilyCategory category = access.category(item.getFamilyCategoryId());
        access.require(category, PermissionConstants.NODE_DELETE);
        quotaGuard.requirePersonSlot(category.getFamilyId());

        Long personId = item.getPersonId();
        jdbc.update("INSERT INTO persons SELECT * FROM jsonb_populate_record(NULL::persons, ?::jsonb)", item.getPersonJson());
        // Cha mẹ có thể đã bị xoá sau đó
        for (String column : List.of("father_id", "mother_id", "root_person_id")) {
            jdbc.update("UPDATE persons SET " + column + " = NULL WHERE person_id = ? AND " + column + " IS NOT NULL "
                    + "AND NOT EXISTS (SELECT 1 FROM persons x WHERE x.person_id = persons." + column + ")", personId);
        }
        jdbc.update("INSERT INTO person_relationships SELECT r.* FROM jsonb_populate_recordset(NULL::person_relationships, ?::jsonb) r "
                + "WHERE EXISTS (SELECT 1 FROM persons a WHERE a.person_id = r.person_id) "
                + "AND EXISTS (SELECT 1 FROM persons b WHERE b.person_id = r.partner_id)", item.getRelationsJson());

        category.setTotalPerson((category.getTotalPerson() == null ? 0L : category.getTotalPerson()) + 1);
        categoryRepo.save(category);
        trashRepo.delete(item);
        return personId;
    }

    /** Mỗi đêm xoá hẳn những mục quá hạn khôi phục cùng dữ liệu đi kèm. */
    @Scheduled(cron = "0 30 0 * * ?")
    @Transactional
    public void purgeExpired() {
        List<DeletedPerson> expired = trashRepo.findAllByCreatedAtBefore(Instant.now().minus(KEEP));
        cleaner.deletePersonData(Lookups.idsOf(expired, DeletedPerson::getPersonId));
        cleaner.purge(expired);
    }
}
