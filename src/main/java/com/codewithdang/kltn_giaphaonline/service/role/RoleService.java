package com.codewithdang.kltn_giaphaonline.service.role;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.Role;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {
    Role createRole(CreateRoleReq request, List<RoleDTO> roles);

    void assignRoleToAccount(Account account, String roleName);

    Role addPermissionToRole(String roleName, UpdateRoleReq req, List<RoleDTO> roles);

    void removePermissionFromRole(String roleName, UpdateRoleReq req, List<RoleDTO> roles);

    void deleteRole(String roleName, List<RoleDTO> roles);

    List<Role> getAllRoles();

    List<RoleRes> getRoleByCurrentAccount();

    List<RoleRes> getCurrentRoleByFamilyId(Long familyId);

    PageResponse<RoleRes> getAll(String keyword, Integer scopeType, Pageable pageable);

    boolean isSystemAccount();
}
