package com.codewithdang.kltn_giaphaonline.service.post;

import java.util.UUID;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyPostReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyPostRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface FamilyPostService {
    FamilyPostRes create(Long familyId, FamilyPostReq req, MultipartFile thumbnail);

    FamilyPostRes update(Long familyId, Long postId, FamilyPostReq req, MultipartFile thumbnail);

    void delete(Long familyId, Long postId);

    FamilyPostRes getById(Long familyId, Long postId);

    PageResponse<FamilyPostRes> getByFamily(Long familyId, Long categoryId, Integer status, String keyword, Pageable pageable);

    String uploadMedia(Long familyId, MultipartFile file);

    String mediaUrl(Long familyId, UUID folder, String fileName);
}
