package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.service.assembler.RoleViewAssembler;
import com.codewithdang.kltn_giaphaonline.service.role.RoleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPath.Role.BASE)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Roles Management")
public class RoleController {

    SecurityUtils securityUtils;
    RoleService roleService;
    RoleViewAssembler roleViews;

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<RoleRes>>> getAllByPaged(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) Integer scopeType,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.GET_ROLES_SUCCESS,
                roleService.getAll(keyword, scopeType, pageable)));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<RoleRes>> createRole(@Valid @RequestBody CreateRoleReq req) {
        return ResponseEntity.status(201).body(ApiResponse.success(201, MessageKeys.Role.CREATE_ROLE_SUCCESS,
                roleViews.toRes(roleService.createRole(req, securityUtils.getCurrentRoles()))));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Role.ADD_PERMISSION)
    public ResponseEntity<ApiResponse<RoleRes>> addPermission(
            @PathVariable String roleName,
            @Valid @RequestBody UpdateRoleReq req) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.ADD_PERMISSION_TO_ROLE_SUCCESS,
                roleViews.toRes(roleService.addPermissionToRole(roleName, req, securityUtils.getCurrentRoles()))));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Role.REMOVE_PERMISSION)
    public ResponseEntity<ApiResponse<Void>> removePermissions(
            @PathVariable String roleName,
            @Valid @RequestBody UpdateRoleReq req) {
        roleService.removePermissionFromRole(roleName, req, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.REMOVE_PERMISSION_FROM_ROLE_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Role.BY_NAME)
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable String roleName) {
        roleService.deleteRole(roleName, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.DELETE_ROLE_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Role.ME)
    ResponseEntity<ApiResponse<List<RoleRes>>> getRoleByCurrentAccount() {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.GET_ROLE_BY_CURRENT_ACCOUNT_SUCCESS,
                roleService.getRoleByCurrentAccount()));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Role.ME_FAMILY)
    ResponseEntity<ApiResponse<List<RoleRes>>> getRoleByFamilyId(@PathVariable Long familyId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.GET_ROLE_BY_FAMILY_SUCCESS,
                roleService.getCurrentRoleByFamilyId(familyId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Role.ME_IS_SYSTEM)
    ResponseEntity<ApiResponse<Boolean>> isSystemAccount() {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Role.CHECK_SYSTEM_ACCOUNT_SUCCESS,
                roleService.isSystemAccount()));
    }
}
