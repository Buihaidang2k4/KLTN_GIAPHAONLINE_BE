package com.codewithdang.kltn_giaphaonline.service.cleanup;

import com.codewithdang.kltn_giaphaonline.service.treeextra.TreeExtraCleaner;
import com.codewithdang.kltn_giaphaonline.repository.FundTransactionRepo;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.repository.*;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nơi duy nhất định nghĩa "xoá cái này thì phải xoá kèm những gì".
 *
 * <p>Database không còn ràng buộc khoá ngoại nên không có gì tự chặn dữ liệu mồ côi; mọi thao tác xoá
 * bản ghi cha đều phải đi qua lớp này. Luôn chạy trong transaction của service gọi nó; file trên kho
 * lưu trữ chỉ bị xoá sau khi transaction đã commit.</p>
 */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class FamilyDataCleaner {

    private final FamilyRepo familyRepo;
    private final FamilyMemberRepo memberRepo;
    private final FamilyInvitationRepo invitationRepo;
    private final FamilySubscriptionRepo subscriptionRepo;
    private final FamilyCategoryRepo categoryRepo;
    private final PersonRepo personRepo;
    private final PersonRelationshipRepo relationshipRepo;
    private final CeremonyRepo ceremonyRepo;
    private final CeremonyTimelineRepo timelineRepo;
    private final CeremonyTimelinePreparationRepo preparationRepo;
    private final AlbumRepo albumRepo;
    private final AlbumMediaRepo albumMediaRepo;
    private final FamilyEventRepo eventRepo;
    private final FamilyAchievementRepo achievementRepo;
    private final FamilyPostRepo postRepo;
    private final FamilyPostCategoryRepo postCategoryRepo;
    private final MinioService minioService;
    private final FundTransactionRepo fundRepo;
    private final TreeExtraCleaner treeExtraCleaner;

    /**
     * Xoá dòng họ cùng toàn bộ dữ liệu của nó. Lịch sử thanh toán và nhật ký hoạt động được GIỮ LẠI
     * để đối soát.
     */
    public void deleteFamily(Long familyId) {
        deleteTreeBranches(Lookups.idsOf(categoryRepo.findAllByFamilyId(familyId), FamilyCategory::getFamilyCategoryId));
        deleteCeremonies(Lookups.idsOf(ceremonyRepo.findAllByFamilyId(familyId), Ceremony::getCeremonyId));
        deleteAlbums(albumRepo.findAllByFamilyId(familyId));

        List<FamilyAchievement> achievements = achievementRepo.findAllByFamilyId(familyId);
        deleteFilesAfterCommit(achievements.stream().map(FamilyAchievement::getEvidencePath).toList());
        achievementRepo.deleteAllInBatch(achievements);

        eventRepo.deleteByFamilyId(familyId);
        fundRepo.deleteByFamilyId(familyId);
        deleteFilesAfterCommit(postRepo.findAllByFamilyId(familyId).stream().map(FamilyPost::getThumbnailPath).toList());
        postRepo.deleteByFamilyId(familyId);
        postCategoryRepo.deleteByFamilyId(familyId);
        invitationRepo.deleteByFamilyId(familyId);
        subscriptionRepo.deleteByFamilyId(familyId);
        memberRepo.deleteByFamilyId(familyId);
        familyRepo.deleteById(familyId);
    }

    /** Xoá các nhánh cây: người trong nhánh, quan hệ vợ chồng và ảnh đại diện của họ. */
    public void deleteTreeBranches(Collection<Long> categoryIds) {
        if (categoryIds.isEmpty()) return;
        List<Person> persons = personRepo.findAllByFamilyCategoryIdIn(categoryIds);
        if (!persons.isEmpty()) {
            List<Long> personIds = Lookups.idsOf(persons, Person::getPersonId);
            deleteFilesAfterCommit(persons.stream().map(Person::getAvatarPath).toList());
            deleteFilesAfterCommit(persons.stream().map(Person::getGraveImagePath).toList());
            relationshipRepo.deleteAllByPersonIds(personIds);
            // Người ở nhánh khác có thể đang trỏ tới người sắp xoá
            personRepo.detachFather(personIds);
            personRepo.detachMother(personIds);
            personRepo.detachRootPerson(personIds);
            personRepo.deleteByPersonIdIn(personIds);
        }
        treeExtraCleaner.deleteForBranches(categoryIds, Lookups.idsOf(persons, Person::getPersonId));
        categoryRepo.deleteAllByIdInBatch(categoryIds);
    }

    /** Xoá phong tục cùng các bước thực hiện và vật phẩm chuẩn bị. */
    public void deleteCeremonies(Collection<Long> ceremonyIds) {
        if (ceremonyIds.isEmpty()) return;
        deleteTimelines(Lookups.idsOf(timelineRepo.findAllByCeremonyIdInOrderByStepOrder(ceremonyIds),
                CeremonyTimeline::getTimelineId));
        ceremonyRepo.deleteAllByIdInBatch(ceremonyIds);
    }

    /** Xoá bước thực hiện cùng vật phẩm chuẩn bị của bước đó. */
    public void deleteTimelines(Collection<Long> timelineIds) {
        if (timelineIds.isEmpty()) return;
        preparationRepo.deleteByTimelineIdIn(timelineIds);
        timelineRepo.deleteAllByIdInBatch(timelineIds);
    }

    /** Xoá album cùng media bên trong. */
    public void deleteAlbums(List<Album> albums) {
        if (albums.isEmpty()) return;
        List<Long> albumIds = Lookups.idsOf(albums, Album::getAlbumId);
        List<String> storedFiles = new ArrayList<>();
        for (AlbumMedia media : albumMediaRepo.findAllByAlbumIdIn(albumIds)) {
            // Liên kết ngoài không có file trong kho
            if (media.getMediaType() != TypeConstants.MediaType.LINK) storedFiles.add(media.getMediaPath());
            storedFiles.add(media.getThumbnailPath());
        }
        deleteFilesAfterCommit(storedFiles);
        albumMediaRepo.deleteByAlbumIdIn(albumIds);
        albumRepo.deleteAllByIdInBatch(albumIds);
    }

    private void deleteFilesAfterCommit(List<String> paths) {
        List<String> existing = paths.stream().filter(Objects::nonNull).filter(path -> !path.isBlank()).toList();
        if (!existing.isEmpty()) {
            TransactionUtils.afterCommit(() -> existing.forEach(minioService::deleteFile));
        }
    }
}
