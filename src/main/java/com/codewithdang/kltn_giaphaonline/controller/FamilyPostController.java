package com.codewithdang.kltn_giaphaonline.controller;

import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyPostReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyPostRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.post.FamilyPostService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Bài viết của một dòng họ. Quyền được kiểm tra trong service theo {@code familyId} trên đường dẫn. */
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPath.FamilyPost.BASE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyPostController {

    FamilyPostService familyPostService;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FamilyPostRes>> create(
            @PathVariable Long familyId,
            @Valid @RequestPart("data") FamilyPostReq req,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnail
    ) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyPost.CREATE_POST_SUCCESS,
                familyPostService.create(familyId, req, thumbnail)));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(value = ApiPath.FamilyPost.BY_ID, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FamilyPostRes>> update(
            @PathVariable Long familyId,
            @PathVariable Long postId,
            @Valid @RequestPart("data") FamilyPostReq req,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnail
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyPost.UPDATE_POST_SUCCESS,
                familyPostService.update(familyId, postId, req, thumbnail)));
    }

    /** Ảnh, video chèn trong nội dung bài. Trả đường dẫn cố định để lưu vào HTML. */
    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.FamilyPost.MEDIA, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadMedia(
            @PathVariable Long familyId, @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyPost.UPLOAD_MEDIA_SUCCESS,
                familyPostService.uploadMedia(familyId, file)));
    }

    /** Chuyển hướng tới đường dẫn tạm của kho lưu trữ sau khi kiểm tra quyền xem. */
    @GetMapping(ApiPath.FamilyPost.MEDIA_FILE)
    public ResponseEntity<Void> media(
            @PathVariable Long familyId, @PathVariable UUID folder, @PathVariable String fileName) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(familyPostService.mediaUrl(familyId, folder, fileName)))
                .build();
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.FamilyPost.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long familyId, @PathVariable Long postId) {
        familyPostService.delete(familyId, postId);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyPost.DELETE_POST_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.FamilyPost.BY_ID)
    public ResponseEntity<ApiResponse<FamilyPostRes>> getById(@PathVariable Long familyId, @PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyPost.GET_POST_SUCCESS,
                familyPostService.getById(familyId, postId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FamilyPostRes>>> getByFamily(
            @PathVariable Long familyId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyPost.GET_POSTS_SUCCESS,
                familyPostService.getByFamily(familyId, categoryId, status, keyword, pageable)));
    }
}
