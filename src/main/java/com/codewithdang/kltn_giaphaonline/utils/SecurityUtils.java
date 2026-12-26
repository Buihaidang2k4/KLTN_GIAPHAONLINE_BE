package com.codewithdang.kltn_giaphaonline.utils;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.service.access.RolePermissionCache;
import org.springframework.security.core.GrantedAuthority;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final AccountRepo accountRepo;
    private final RolePermissionCache rolePermissionCache;

    public Account getCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return accountRepo.findByEmail(authentication.getName())
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));
    }

    public Optional<Account> getCurrentAccountOptional() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
                return Optional.empty();
            }
            return accountRepo.findByEmail(authentication.getName());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public String getCurrentEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : null;
    }

    /** Vai trò của người đang đăng nhập (theo token) kèm quyền hiện hành trong CSDL. */
    public List<RoleDTO> getCurrentRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return List.of();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .map(name -> new RoleDTO(name, rolePermissionCache.permissionsOf(name)))
                .toList();
    }
}
