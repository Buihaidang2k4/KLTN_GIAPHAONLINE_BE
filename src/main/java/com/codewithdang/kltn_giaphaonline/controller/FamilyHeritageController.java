package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.FundTransactionReq;
import com.codewithdang.kltn_giaphaonline.dto.request.GraveReq;
import com.codewithdang.kltn_giaphaonline.dto.response.*;
import com.codewithdang.kltn_giaphaonline.service.fund.FundService;
import com.codewithdang.kltn_giaphaonline.service.tree.grave.GraveService;
import com.codewithdang.kltn_giaphaonline.service.tree.kinship.KinshipService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Tra cứu xưng hô, quỹ dòng họ và phần mộ. Quyền được kiểm trong từng service. */
@RestController
@RequestMapping(ApiPath.Heritage.BASE)
@RequiredArgsConstructor
@Tag(name = "Family Heritage")
public class FamilyHeritageController {

    private final KinshipService kinshipService;
    private final FundService fundService;
    private final GraveService graveService;

    @GetMapping(ApiPath.Heritage.KINSHIP_PEOPLE)
    public ResponseEntity<ApiResponse<List<KinshipPersonRes>>> kinshipPeople(@PathVariable Long familyId) {
        return ok(MessageKeys.Heritage.KINSHIP_SUCCESS, kinshipService.people(familyId));
    }

    @GetMapping(ApiPath.Heritage.KINSHIP)
    public ResponseEntity<ApiResponse<KinshipRes>> kinship(
            @PathVariable Long familyId, @RequestParam Long fromId, @RequestParam Long toId) {
        return ok(MessageKeys.Heritage.KINSHIP_SUCCESS, kinshipService.lookup(familyId, fromId, toId));
    }

    @GetMapping(ApiPath.Heritage.FUND)
    public ResponseEntity<ApiResponse<PageResponse<FundTransactionRes>>> fund(
            @PathVariable Long familyId,
            @RequestParam(required = false) Integer fundType,
            @PageableDefault(sort = "entryDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ok(MessageKeys.Heritage.FUND_SUCCESS, fundService.list(familyId, fundType, pageable));
    }

    @GetMapping(ApiPath.Heritage.FUND_SUMMARY)
    public ResponseEntity<ApiResponse<FundSummaryRes>> fundSummary(@PathVariable Long familyId) {
        return ok(MessageKeys.Heritage.FUND_SUCCESS, fundService.summary(familyId));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.Heritage.FUND)
    public ResponseEntity<ApiResponse<FundTransactionRes>> createEntry(
            @PathVariable Long familyId, @Valid @RequestBody FundTransactionReq req) {
        return ok(MessageKeys.Heritage.FUND_SAVED, fundService.create(familyId, req));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Heritage.FUND_BY_ID)
    public ResponseEntity<ApiResponse<FundTransactionRes>> updateEntry(
            @PathVariable Long familyId, @PathVariable Long entryId, @Valid @RequestBody FundTransactionReq req) {
        return ok(MessageKeys.Heritage.FUND_SAVED, fundService.update(familyId, entryId, req));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Heritage.FUND_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteEntry(@PathVariable Long familyId, @PathVariable Long entryId) {
        fundService.delete(familyId, entryId);
        return ok(MessageKeys.Heritage.FUND_DELETED, null);
    }

    @GetMapping(ApiPath.Heritage.GRAVES)
    public ResponseEntity<ApiResponse<PageResponse<GraveRes>>> graves(
            @PathVariable Long familyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long generation,
            @RequestParam(required = false) Boolean pinned,
            @PageableDefault(sort = {"generation", "fullName"}) Pageable pageable) {
        return ok(MessageKeys.Heritage.GRAVE_SUCCESS,
                graveService.list(familyId, keyword, generation, pinned, pageable));
    }

    @GetMapping(ApiPath.Heritage.GRAVE_MARKERS)
    public ResponseEntity<ApiResponse<List<GraveMarkerRes>>> graveMarkers(
            @PathVariable Long familyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long generation,
            @RequestParam(required = false) Boolean pinned) {
        return ok(MessageKeys.Heritage.GRAVE_SUCCESS, graveService.markers(familyId, keyword, generation, pinned));
    }

    @GetMapping(ApiPath.Heritage.GRAVE_OPTIONS)
    public ResponseEntity<ApiResponse<GraveOptionsRes>> graveOptions(@PathVariable Long familyId) {
        return ok(MessageKeys.Heritage.GRAVE_SUCCESS, graveService.options(familyId));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Heritage.GRAVE_BY_PERSON)
    public ResponseEntity<ApiResponse<GraveRes>> updateGrave(
            @PathVariable Long familyId, @PathVariable Long personId, @Valid @RequestBody GraveReq req) {
        return ok(MessageKeys.Heritage.GRAVE_SAVED, graveService.update(familyId, personId, req));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PostMapping(value = ApiPath.Heritage.GRAVE_IMAGE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<GraveRes>> updateGraveImage(
            @PathVariable Long familyId, @PathVariable Long personId, @RequestPart("image") MultipartFile image) {
        return ok(MessageKeys.Heritage.GRAVE_SAVED, graveService.updateImage(familyId, personId, image));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Heritage.GRAVE_BY_PERSON)
    public ResponseEntity<ApiResponse<Void>> deleteGrave(@PathVariable Long familyId, @PathVariable Long personId) {
        graveService.delete(familyId, personId);
        return ok(MessageKeys.Heritage.GRAVE_DELETED, null);
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String key, T data) {
        return ResponseEntity.ok(ApiResponse.success(200, key, data));
    }
}
