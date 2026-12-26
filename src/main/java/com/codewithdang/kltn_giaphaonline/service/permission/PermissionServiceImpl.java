package com.codewithdang.kltn_giaphaonline.service.permission;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.service.assembler.RoleViewAssembler;
import com.codewithdang.kltn_giaphaonline.dto.request.CreatePermissionReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdatePermissionReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PermissionRes;
import com.codewithdang.kltn_giaphaonline.entity.Permission;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PermissionMapper;
import com.codewithdang.kltn_giaphaonline.repository.PermissionRepo;
import com.codewithdang.kltn_giaphaonline.repository.RolePermissionRepo;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import org.springframework.data.domain.Pageable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionServiceImpl implements PermissionService {
    RoleViewAssembler roleViewAssembler;
    PermissionRepo permissionRepo;
    RolePermissionRepo rolePermissionRepo;
    PageMapper pageMapper;
    PermissionMapper permissionMapper;

    @Override
    @Transactional
    public Permission createPermission(CreatePermissionReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PERMISSION_MANAGE), true);

        if (permissionRepo.existsById(req.name()))
            throw new AppException(ErrorCode.PERMISSION_EXISTED);

        // check scope
        Integer scopeType = req.scopeType();
        if (TypeConstants.RoleScopeType.nameOf(scopeType) == null) {
            throw new AppException(ErrorCode.ROLE_PERMISSION_SCOPE_MISMATCH);
        }

        Permission permission = Permission.builder()
                .name(req.name())
                .scopeType(scopeType)
                .description(req.description())
                .build();

        Permission saved = permissionRepo.save(permission);
        log.info("Created permission with name {}", saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public Permission updatePermission(String permissionName, UpdatePermissionReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PERMISSION_MANAGE), true);

        Permission permission = permissionRepo.findById(permissionName)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_EXISTED));

        Integer scopeType = req.scopeType();
        if (TypeConstants.RoleScopeType.nameOf(scopeType) == null) {
            throw new AppException(ErrorCode.ROLE_PERMISSION_SCOPE_MISMATCH);
        }

        permission.setScopeType(scopeType);
        if (req.description() != null) permission.setDescription(req.description());

        return permissionRepo.save(permission);
    }

    @Override
    @Transactional
    public void deletePermission(String permissionName, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PERMISSION_MANAGE), true);

        Permission permission = permissionRepo.findById(permissionName)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_EXISTED));

        boolean isUse = rolePermissionRepo.existsByPermissionName(permissionName);
        if (isUse)
            throw new AppException(ErrorCode.PERMISSION_IS_ALREADY_USED);

        permissionRepo.delete(permission);
        log.info("Deleted permission: {}", permissionName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getPermissions() {
        return permissionRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PermissionRes> getAllPaged(String keyword, Integer scopeType, Pageable pageable) {
                return pageMapper.toPageResponse(
                permissionRepo.searchByNameAndScope(keyword, scopeType, pageable),
                roleViewAssembler::toRes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionRes> getAllByScopeType(Integer scopeType) {
                return permissionRepo.findAllByScope(scopeType).stream()
                .map(roleViewAssembler::toRes)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Permission getPermission(String permissionName) {
        return permissionRepo.findById(permissionName)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_EXISTED));
    }

}
