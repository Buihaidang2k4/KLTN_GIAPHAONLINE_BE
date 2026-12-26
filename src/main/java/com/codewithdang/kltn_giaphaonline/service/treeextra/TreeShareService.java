package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PublicTreeRes;
import com.codewithdang.kltn_giaphaonline.dto.response.ShareLinkRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.service.tree.node.FamilyTreeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.entity.TreeShare;
import com.codewithdang.kltn_giaphaonline.repository.TreeShareRepo;

/** Link chỉ xem: ai có link đều xem được, nên chỉ trả về thông tin ít nhạy cảm. */
@Service
@RequiredArgsConstructor
public class TreeShareService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final TreeShareRepo shareRepo;
    private final TreeExtraAccess access;
    private final FamilyTreeService treeService;

    @Transactional(readOnly = true)
    public List<ShareLinkRes> list(Long categoryId) {
        access.require(access.category(categoryId), PermissionConstants.FAM_WRITE);
        return shareRepo.findAllByFamilyCategoryIdOrderByCreatedAtDesc(categoryId).stream()
                .filter(s -> s.getExpiresAt().isAfter(Instant.now()))
                .map(this::toLink)
                .toList();
    }

    @Transactional
    public ShareLinkRes create(Long categoryId, int days) {
        Long actorId = access.require(access.category(categoryId), PermissionConstants.FAM_WRITE).getAccountId();
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        TreeShare share = new TreeShare();
        share.setFamilyCategoryId(categoryId);
        share.setCreatedBy(actorId);
        share.setToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        share.setExpiresAt(Instant.now().plus(Duration.ofDays(Math.max(1, Math.min(days, 365)))));
        return toLink(shareRepo.save(share));
    }

    @Transactional
    public void revoke(Long shareId) {
        TreeShare share = shareRepo.findById(shareId)
                .orElseThrow(() -> new AppException(ErrorCode.SHARE_INVALID));
        access.require(access.category(share.getFamilyCategoryId()), PermissionConstants.FAM_WRITE);
        shareRepo.delete(share);
    }

    @Transactional(readOnly = true)
    public PublicTreeRes view(String token) {
        TreeShare share = shareRepo.findByToken(token)
                .filter(s -> s.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new AppException(ErrorCode.SHARE_INVALID));
        FamilyCategory category = access.category(share.getFamilyCategoryId());
        List<FamilyTreeNodeRes> people = treeService.buildTree(category);
        for (FamilyTreeNodeRes person : people) {
            person.setPhoneNumber(null);
            person.setPlaceOfResidence(null);
            person.setAvatarPath(null);
            // Người còn sống chỉ lộ tên và vị trí trên cây
            if (!Integer.valueOf(StatusConstants.Life.DECEASED).equals(person.getLifeStatus())) {
                person.setBirthDate(null);
                person.setBiography(null);
                person.setOriginPlace(null);
                person.setAvatarUrl(null);
            }
        }
        return new PublicTreeRes(category.getFamilyName(), people);
    }

    private ShareLinkRes toLink(TreeShare share) {
        return new ShareLinkRes(share.getId(), share.getToken(), share.getCreatedAt(), share.getExpiresAt());
    }
}
