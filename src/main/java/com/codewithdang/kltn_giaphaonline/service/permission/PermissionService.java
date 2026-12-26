package com.codewithdang.kltn_giaphaonline.service.permission;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.dto.request.CreatePermissionReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdatePermissionReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PermissionRes;
import com.codewithdang.kltn_giaphaonline.entity.Permission;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PermissionService {
    Permission createPermission(CreatePermissionReq req, List<RoleDTO> roles);

    Permission updatePermission(String permissionName, UpdatePermissionReq req, List<RoleDTO> roles);

    void deletePermission(String permissionName, List<RoleDTO> roles);

    List<Permission> getPermissions();

    PageResponse<PermissionRes> getAllPaged(String keyword, Integer scopeType, Pageable pageable);

    List<PermissionRes> getAllByScopeType(Integer scopeType);

    Permission getPermission(String permissionName);
}
