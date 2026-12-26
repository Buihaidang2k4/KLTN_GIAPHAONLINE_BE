package com.codewithdang.kltn_giaphaonline.service.role;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.service.access.RolePermissionCache;
import org.springframework.data.domain.Page;
import com.codewithdang.kltn_giaphaonline.service.assembler.RoleViewAssembler;
import com.codewithdang.kltn_giaphaonline.repository.FamilyInvitationRepo;
import java.util.ArrayList;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.*;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleServiceImpl implements RoleService {
    RoleViewAssembler roleViews;
    FamilyInvitationRepo familyInvitationRepo;
    RoleRepo roleRepository;
    AccountRoleRepo accountRoleRepo;
    PermissionRepo permissionRepo;
    RolePermissionRepo rolePermissionRepo;
    SecurityUtils securityUtils;
    FamilyMemberRepo familyMemberRepo;
    PageMapper pageMapper;
    RolePermissionCache rolePermissionCache;

    @Override
    @Transactional
    public Role createRole(CreateRoleReq request, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        if (roleRepository.existsRolesByName(request.name()))
            throw new AppException(ErrorCode.ROLE_EXISTED);

        if (request.scopeType() == null) {
            throw new AppException(ErrorCode.SCOPE_TYPE_IS_NULL);
        }

        if (TypeConstants.RoleScopeType.nameOf(request.scopeType()) == null) {
            throw new AppException(ErrorCode.ROLE_PERMISSION_SCOPE_MISMATCH);
        }

        Role role = Role.builder()
                .name(request.name())
                .scopeType(request.scopeType())
                .description(request.description())
                .build();

        return roleRepository.save(role);
    }

    @Override
    public void assignRoleToAccount(Account account, String roleName) {
        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        accountRoleRepo.save(AccountRole.builder()
                .accountId(account.getAccountId())
                .roleName(role.getName())
                .build());
    }

    /** Gán thêm quyền cho vai trò. Chỉ nhận quyền cùng phạm vi (hệ thống hoặc gia phả) và bỏ qua quyền đã có. */
    @Override
    @Transactional
    public Role addPermissionToRole(String roleName, UpdateRoleReq request, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

        if (request.description() != null)
            role.setDescription(request.description());

        List<Permission> foundPermissions = permissionRepo.findAllById(request.permissions());
        if (foundPermissions.size() != request.permissions().size()) {
            log.error("Some of the requested permissions do not exist");
            throw new AppException(ErrorCode.PERMISSION_NOT_EXISTED);
        }

        boolean hasDifferentScope = foundPermissions.stream().
                anyMatch(permission -> permission.getScopeType() != role.getScopeType());

        if (hasDifferentScope) {
            log.error("Permission scope differs from role. Role: {}, scope: {}", role.getName(), role.getScopeType());
            throw new AppException(ErrorCode.ROLE_PERMISSION_SCOPE_MISMATCH);
        }

        Set<String> existingPermissionNames = rolePermissionRepo.findByRoleName(roleName)
                .stream()
                .map(RolePermission::getPermissionName)
                .collect(Collectors.toSet());

        List<RolePermission> newRolePermission = foundPermissions.stream()
                .filter(p -> !existingPermissionNames.contains(p.getName()))
                .map(p -> RolePermission.builder()
                        .roleName(role.getName())
                        .permissionName(p.getName())
                        .build())
                .toList();

        if (!newRolePermission.isEmpty()) {
            rolePermissionRepo.saveAll(newRolePermission);
            rolePermissionCache.evict(role.getName());
        }

        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public void removePermissionFromRole(String roleName, UpdateRoleReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        List<RolePermission> toRemove = rolePermissionRepo.findByRoleNameAndPermissionNameIn(roleName, req.permissions());

        if (toRemove.isEmpty()) {
            throw new AppException(ErrorCode.PERMISSION_NOT_ASSIGNED_TO_ROLE);
        }

        rolePermissionRepo.deleteAllInBatch(toRemove);
        rolePermissionCache.evict(roleName);

        log.info("Removed {} permissions from role {}", toRemove.size(), roleName);
    }

    @Override
    @Transactional
    public void deleteRole(String roleName, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        // Không còn khoá ngoại nên phải tự kiểm tra mọi nơi đang giữ tên vai trò này
        boolean roleUsed = accountRoleRepo.existsByRoleName(role.getName())
                || familyMemberRepo.existsByRoleName(role.getName())
                || familyInvitationRepo.existsByRoleName(role.getName());
        if (roleUsed)
            throw new AppException(ErrorCode.ROLE_IS_ALREADY_USED);
        rolePermissionRepo.deleteByRoleName(role.getName());
        roleRepository.delete(role);
        rolePermissionCache.evict(role.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoleRes> getAll(String keyword, Integer scopeType, Pageable pageable) {
                Page<Role> roles = roleRepository.searchByNameAndScope(keyword, scopeType, pageable);
        return pageMapper.toPageResponse(roles, new ArrayList<>(roleViews.toResByName(roles.getContent()).values()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSystemAccount() {
        Account account = securityUtils.getCurrentAccount();
        return roleRepository.findAllById(roleNamesOf(account))
                .stream()
                .anyMatch(role -> role.getScopeType() == TypeConstants.RoleScopeType.SYSTEM);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleRes> getRoleByCurrentAccount() {
        Account account = securityUtils.getCurrentAccount();

        // Vai trò toàn cục của tài khoản + vai trò của tài khoản trong từng dòng họ
        List<String> familyRoleNames = familyMemberRepo.findAllByAccountId(account.getAccountId())
                .stream()
                .map(FamilyMember::getRoleName)
                .toList();

        return Stream.concat(
                roleViews.toResByRoleNames(roleNamesOf(account)).values().stream(),
                roleViews.toResByRoleNames(familyRoleNames).values().stream()
        ).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleRes> getCurrentRoleByFamilyId(Long familyId) {
        Account account = securityUtils.getCurrentAccount();
        FamilyMember member = familyMemberRepo
                .findByFamilyIdAndAccountId(familyId, account.getAccountId())
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_MEMBER_NOT_EXISTED));
        if (member.getRoleName() == null) return List.of();
        return List.copyOf(roleViews.toResByRoleNames(List.of(member.getRoleName())).values());
    }

    private List<String> roleNamesOf(Account account) {
        return accountRoleRepo.findAllByAccountId(account.getAccountId()).stream()
                .map(AccountRole::getRoleName)
                .toList();
    }

}
