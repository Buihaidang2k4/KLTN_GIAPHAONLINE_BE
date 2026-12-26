package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.ImportPersonReq;
import com.codewithdang.kltn_giaphaonline.dto.request.MemorialReq;
import com.codewithdang.kltn_giaphaonline.dto.request.ProposalReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.MemorialRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PersonPhotoRes;
import com.codewithdang.kltn_giaphaonline.dto.response.ProposalRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PublicTreeRes;
import com.codewithdang.kltn_giaphaonline.dto.response.ShareLinkRes;
import com.codewithdang.kltn_giaphaonline.dto.response.TrashItemRes;
import com.codewithdang.kltn_giaphaonline.service.treeextra.MemorialService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.PersonMediaService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.PersonTrashService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.ProposalService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.QrService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.TreeEditService;
import com.codewithdang.kltn_giaphaonline.service.treeextra.TreeShareService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/** Tiện ích của cây gia phả: thùng rác, nhập liệu, chia sẻ, album, tưởng niệm và đề xuất. */
@RestController
@RequestMapping(ApiPath.PREFIX)
@RequiredArgsConstructor
@Tag(name = "Family Tree Tools")
public class TreeExtraController {
    private final PersonTrashService trashService;
    private final TreeEditService editService;
    private final QrService qrService;
    private final TreeShareService shareService;
    private final PersonMediaService mediaService;
    private final MemorialService memorialService;
    private final ProposalService proposalService;

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.TreeTools.TRASH)
    public ResponseEntity<ApiResponse<List<TrashItemRes>>> trash(@PathVariable Long categoryId) {
        return ok(trashService.list(categoryId));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PostMapping(ApiPath.TreeTools.TRASH_RESTORE)
    public ResponseEntity<ApiResponse<Long>> restore(@PathVariable Long trashId) {
        return ok(trashService.restore(trashId));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.TreeTools.CHILD_ORDER)
    public ResponseEntity<ApiResponse<Void>> orderChildren(@PathVariable Long parentId, @RequestBody List<Long> childIds) {
        editService.orderChildren(parentId, childIds);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.TreeTools.IMPORT)
    public ResponseEntity<ApiResponse<Integer>> importPeople(@PathVariable Long categoryId,
            @RequestBody List<@Valid ImportPersonReq> rows) {
        return ok(editService.importPeople(categoryId, rows));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(value = ApiPath.TreeTools.QR, produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long personId) {
        return qrService.personQr(personId);
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.TreeTools.SHARES)
    public ResponseEntity<ApiResponse<List<ShareLinkRes>>> shares(@PathVariable Long categoryId) {
        return ok(shareService.list(categoryId));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.TreeTools.SHARES)
    public ResponseEntity<ApiResponse<ShareLinkRes>> createShare(@PathVariable Long categoryId, @RequestParam(defaultValue = "30") int days) {
        return ok(shareService.create(categoryId, days));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.TreeTools.SHARE_BY_ID)
    public ResponseEntity<ApiResponse<Void>> revokeShare(@PathVariable Long shareId) {
        shareService.revoke(shareId);
        return ok(null);
    }

    /** Công khai: chỉ cần biết token. Không ghi nhật ký vì người gọi không đăng nhập. */
    @GetMapping(ApiPath.TreeTools.PUBLIC_TREE)
    public ResponseEntity<ApiResponse<PublicTreeRes>> publicTree(@PathVariable String token) {
        return ok(shareService.view(token));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.TreeTools.PHOTOS)
    public ResponseEntity<ApiResponse<List<PersonPhotoRes>>> photos(@PathVariable Long personId) {
        return ok(mediaService.list(personId));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.TreeTools.PHOTOS, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<Void>> addPhoto(@PathVariable Long personId, @RequestParam MultipartFile file,
            @RequestParam(required = false) String caption) {
        mediaService.add(personId, file, caption);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.TreeTools.PHOTO_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deletePhoto(@PathVariable Long mediaId) {
        mediaService.delete(mediaId);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.TreeTools.MEMORIAL)
    public ResponseEntity<ApiResponse<MemorialRes>> memorial(@PathVariable Long personId) {
        return ok(memorialService.get(personId));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.TreeTools.MEMORIAL)
    public ResponseEntity<ApiResponse<Void>> addMemorial(@PathVariable Long personId, @Valid @RequestBody MemorialReq req) {
        memorialService.add(personId, req);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.TreeTools.MEMORIAL_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteMemorial(@PathVariable Long messageId) {
        memorialService.delete(messageId);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.TreeTools.PERSON_PROPOSALS)
    public ResponseEntity<ApiResponse<Void>> propose(@PathVariable Long personId, @Valid @RequestBody ProposalReq req) {
        proposalService.create(personId, req);
        return ok(null);
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.TreeTools.CATEGORY_PROPOSALS)
    public ResponseEntity<ApiResponse<List<ProposalRes>>> proposals(@PathVariable Long categoryId) {
        return ok(proposalService.pending(categoryId));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.TreeTools.PROPOSAL_BY_ID)
    public ResponseEntity<ApiResponse<Void>> review(@PathVariable Long proposalId, @RequestParam boolean approve) {
        proposalService.review(proposalId, approve);
        return ok(null);
    }

    private static <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.TreeExtra.SUCCESS, data));
    }
}
