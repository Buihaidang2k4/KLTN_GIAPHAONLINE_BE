package com.codewithdang.kltn_giaphaonline.service.assembler;

import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.dto.response.PermissionRes;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.entity.Permission;
import com.codewithdang.kltn_giaphaonline.entity.Role;
import com.codewithdang.kltn_giaphaonline.entity.RolePermission;
import com.codewithdang.kltn_giaphaonline.mapper.PermissionMapper;
import com.codewithdang.kltn_giaphaonline.mapper.RoleMapper;
import com.codewithdang.kltn_giaphaonline.repository.PermissionRepo;
import com.codewithdang.kltn_giaphaonline.repository.RolePermissionRepo;
import com.codewithdang.kltn_giaphaonline.repository.RoleRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Ghép vai trò với danh sách quyền của nó; số truy vấn không phụ thuộc số vai trò. */
@Component
@RequiredArgsConstructor
public class RoleViewAssembler {

    private final RoleRepo roleRepo;
    private final RolePermissionRepo rolePermissionRepo;
    private final PermissionRepo permissionRepo;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final Messages messages;

    /** Quyền khởi tạo sẵn lưu mô tả là chính mã quyền: trả câu mô tả theo ngôn ngữ người xem. */
    public PermissionRes toRes(Permission permission) {
        PermissionRes res = permissionMapper.toResponse(permission);
        return new PermissionRes(res.name(), res.scopeType(),
                messages.seeded("permission." + res.name(), res.description(), res.name()));
    }

    /** Vai trò khởi tạo sẵn có mô tả theo ngôn ngữ; vai trò tự tạo hoặc đã sửa mô tả giữ nguyên. */
    private RoleRes localize(RoleRes res) {
        return RoleConstants.find(res.name())
                .map(seed -> new RoleRes(res.name(), res.scopeType(),
                        messages.seeded("role." + seed.name(), res.description(), seed.description()),
                        res.permissions()))
                .orElse(res);
    }

    public RoleRes toRes(Role role) {
        return toResByName(List.of(role)).get(role.getName());
    }

    /** Tên vai trò -> dữ liệu trả về, giữ thứ tự của {@code roles}. */
    public Map<String, RoleRes> toResByName(Collection<Role> roles) {
        Map<String, RoleRes> result = new LinkedHashMap<>();
        if (roles.isEmpty()) return result;

        List<RolePermission> links = rolePermissionRepo.findByRoleNameIn(Lookups.idsOf(roles, Role::getName));
        Map<String, Permission> permissions =
                Lookups.byId(permissionRepo, links, RolePermission::getPermissionName, Permission::getName);

        Map<String, Set<PermissionRes>> permissionsOfRole = new LinkedHashMap<>();
        for (RolePermission link : links) {
            Permission permission = permissions.get(link.getPermissionName());
            if (permission == null) continue;
            permissionsOfRole.computeIfAbsent(link.getRoleName(), name -> new LinkedHashSet<>())
                    .add(toRes(permission));
        }

        for (Role role : roles) {
            result.put(role.getName(),
                    localize(roleMapper.toRes(role, permissionsOfRole.getOrDefault(role.getName(), Set.of()))));
        }
        return result;
    }

    /** Như {@link #toResByName} nhưng đầu vào là tên vai trò. */
    public Map<String, RoleRes> toResByRoleNames(Collection<String> roleNames) {
        List<String> names = roleNames.stream().filter(Objects::nonNull).distinct().toList();
        return names.isEmpty() ? new LinkedHashMap<>() : toResByName(roleRepo.findAllById(names));
    }
}
