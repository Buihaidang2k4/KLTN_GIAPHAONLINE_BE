package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelinePreparationReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelinePreparationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.ceremony.preparation.CeremonyTimelinePreparationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPath.CeremonyTimelinePreparation.BASE)
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Ceremony Timeline Preparation Management")
public class CeremonyTimelinePreparationController {
    SecurityUtils securityUtils;
    CeremonyTimelinePreparationService preparationService;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    ResponseEntity<ApiResponse<CeremonyTimelinePreparationRes>> createPreparation(
            @RequestParam Long timelineId,
            @Valid @RequestBody CeremonyTimelinePreparationReq req) {
        return ResponseEntity.ok(ApiResponse.success(201,
                MessageKeys.CeremonyTimelinePreparation.CREATE_PREPARATION_SUCCESS,
                preparationService.createPreparation(timelineId, req)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.CeremonyTimelinePreparation.BY_ID)
    ResponseEntity<ApiResponse<CeremonyTimelinePreparationRes>> getById(@PathVariable Long preparationId) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.CeremonyTimelinePreparation.GET_PREPARATION_BY_ID_SUCCESS,
                preparationService.getPreparationById(preparationId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.CeremonyTimelinePreparation.BY_TIMELINE)
    ResponseEntity<ApiResponse<PageResponse<CeremonyTimelinePreparationRes>>> getByTimelineId(
            @PathVariable Long timelineId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.CeremonyTimelinePreparation.GET_PREPARATION_BY_TIMELINE_SUCCESS,
                preparationService.getPreparationByTimelineId(pageable, timelineId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CeremonyTimelinePreparationRes>>> getAll(
            @PageableDefault(
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.CeremonyTimelinePreparation.GET_ALL_PREPARATION_SUCCESS,
                preparationService.getPreparationList(pageable, securityUtils.getCurrentRoles())));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.CeremonyTimelinePreparation.BY_ID)
    ResponseEntity<ApiResponse<CeremonyTimelinePreparationRes>> updatePreparation(
            @PathVariable Long preparationId,
            @Valid @RequestBody CeremonyTimelinePreparationReq updateReq) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.CeremonyTimelinePreparation.UPDATE_PREPARATION_SUCCESS,
                preparationService.updatePreparation(preparationId, updateReq)));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.CeremonyTimelinePreparation.BY_ID)
    ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long preparationId) {
        preparationService.deletePreparationById(preparationId);
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.CeremonyTimelinePreparation.DELETE_PREPARATION_SUCCESS,
                null));
    }
}