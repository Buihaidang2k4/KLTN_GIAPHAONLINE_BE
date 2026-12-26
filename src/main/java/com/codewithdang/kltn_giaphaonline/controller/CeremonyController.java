package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyUpdateReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.ceremony.core.CeremonyService;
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
@RequestMapping(ApiPath.Ceremony.BASE)
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Ceremony Management")
public class CeremonyController {
    SecurityUtils securityUtils;
    CeremonyService ceremonyService;

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Ceremony.BY_ID)
    ResponseEntity<ApiResponse<CeremonyRes>> getById(@PathVariable Long ceremonyId) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.Ceremony.GET_CEREMONY_SUCCESS,
                ceremonyService.getCeremonyById(ceremonyId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Ceremony.BY_FAMILY)
    ResponseEntity<ApiResponse<PageResponse<CeremonyRes>>> getByFamilyId(
            @PathVariable("familyId") Long familyId,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.Ceremony.GET_CEREMONY_SUCCESS,
                ceremonyService.getCeremonyByFamilyId(familyId, keyword, pageable)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CeremonyRes>>> getCeremony(
            @PageableDefault(
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.Ceremony.GET_CEREMONY_LIST_SUCCESS,
                ceremonyService.getCeremonyList(pageable, securityUtils.getCurrentRoles())));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    ResponseEntity<ApiResponse<CeremonyRes>> createCeremony(@RequestParam Long familyId, @Valid @RequestBody CeremonyReq ceremonyReq) {
        return ResponseEntity.ok(ApiResponse.success(201,
                MessageKeys.Ceremony.CREATE_CEREMONY_SUCCESS,
                ceremonyService.createCeremony(familyId, ceremonyReq)));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Ceremony.BY_ID)
    ResponseEntity<ApiResponse<CeremonyRes>> updateCeremony(
            @PathVariable Long ceremonyId,
            @Valid @RequestBody CeremonyUpdateReq updateReq) {
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.Ceremony.UPDATE_CEREMONY_SUCCESS,
                ceremonyService.updateCeremony(ceremonyId, updateReq)));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Ceremony.BY_ID)
    ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long ceremonyId
    ) {
        ceremonyService.deleteCeremonyById(ceremonyId);
        return ResponseEntity.ok(ApiResponse.success(200,
                MessageKeys.Ceremony.DELETE_CEREMONY_SUCCESS,
                null));
    }
}
