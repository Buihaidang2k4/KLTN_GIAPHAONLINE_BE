package com.codewithdang.kltn_giaphaonline.service.tree.support;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;
import com.codewithdang.kltn_giaphaonline.repository.query.TreePersonRow;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Nơi duy nhất dựng node cây gia phả theo định dạng FE (thư viện FamilyTree.js) cần.
 */
@Component
@RequiredArgsConstructor
public class FamilyTreeNodeFactory {

    private final MinioService minioService;

    /**
     * @param row              dữ liệu phẳng của một người
     * @param partnerIds       id vợ/chồng
     * @param childIds         id các con
     * @param generationOffset số đời bù thêm của nhánh (tăng khi thêm đời tổ phía trên)
     */
    public FamilyTreeNodeRes toNode(TreePersonRow row, List<Long> partnerIds, List<Long> childIds, long generationOffset) {
        return FamilyTreeNodeRes.builder()
                .id(row.getPersonId())
                .fid(row.getFatherId())
                .mid(row.getMotherId())
                .fidName(row.getFatherName())
                .midName(row.getMotherName())
                .pids(partnerIds)
                .childs(childIds)
                .generation(row.getGeneration() != null ? row.getGeneration() + generationOffset : null)
                .personName(row.getFullName())
                .gender(genderOf(row.getGender()))
                .avatarPath(row.getAvatarPath())
                .avatarUrl(row.getAvatarPath() != null ? minioService.getPresignedUrl(row.getAvatarPath()) : null)
                .biography(row.getBiography())
                .phoneNumber(row.getPhoneNumber())
                .birthDate(row.getBirthDate())
                .deathDate(row.getDeathDate())
                .lifeStatus(row.getLifeStatus())
                .originPlace(row.getOriginPlace())
                .placeOfResidence(row.getPlaceOfResidence())
                .isInFamily(row.isInFamily())
                .birthOrder(row.getBirthOrder())
                .childType(row.getChildType())
                .hasGrave(row.isHasGrave())
                .memorialDate(row.getMemorialDate())
                .build();
    }

    /** Thư viện vẽ cây (Balkan) đòi "male"/"female" nên riêng trường này không trả số. */
    private String genderOf(Integer gender) {
        String name = TypeConstants.Gender.nameOf(gender);
        return name == null ? null : name.toLowerCase(Locale.ROOT);
    }
}
