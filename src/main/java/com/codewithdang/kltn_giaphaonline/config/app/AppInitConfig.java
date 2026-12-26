package com.codewithdang.kltn_giaphaonline.config.app;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import com.codewithdang.kltn_giaphaonline.dto.request.CreatePermissionReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateRoleReq;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import com.codewithdang.kltn_giaphaonline.entity.Role;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.AccountRoleRepo;
import com.codewithdang.kltn_giaphaonline.repository.PermissionRepo;
import com.codewithdang.kltn_giaphaonline.repository.RoleRepo;
import com.codewithdang.kltn_giaphaonline.service.account.AccountService;
import com.codewithdang.kltn_giaphaonline.service.permission.PermissionService;
import com.codewithdang.kltn_giaphaonline.service.role.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppInitConfig {
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${app.seed-admin.email}")
    String adminEmail;

    /** Để trống thì không tạo tài khoản quản trị (bắt buộc đặt ADMIN_PASSWORD ở môi trường thật). */
    @NonFinal
    @Value("${app.seed-admin.password:}")
    String adminPassword;

    /** Chạy mỗi lần khởi động: bổ sung quyền và vai trò còn thiếu theo enum, rồi tạo tài khoản quản trị hệ thống. */
    @Bean
    ApplicationRunner initApplicationRunner(AccountService accountService, PermissionService permissionService, RoleService roleService,
                                            AccountRepo accountRepo, RoleRepo roleRepo, PermissionRepo permissionRepo, AccountRoleRepo accountRoleRepo
    ) {
        return args -> {

            // Lúc khởi động chưa có ai đăng nhập: nêu rõ quyền mà bước khởi tạo dữ liệu cần
            List<RoleDTO> seeder = List.of(new RoleDTO("SEEDER", Set.of(
                    PermissionConstants.SYS_PERMISSION_MANAGE, PermissionConstants.SYS_ROLE_MANAGE)));

            // 1. sync permission - thêm mới nếu chưa có
            for (PermissionConstants.Seed permission : PermissionConstants.SEEDS) {
                if (!permissionRepo.existsById(permission.name())) {
                    permissionService.createPermission(
                            CreatePermissionReq.builder()
                                    .name(permission.name())
                                    .scopeType(permission.scope())
                                    .description(permission.name())
                                    .build(),
                            seeder
                    );
                    log.info("[INIT] Created permission: {}", permission.name());
                }
            }

            // 2. sync role - tạo mới nếu chưa có, cập nhật permission nếu thiếu
            for (RoleConstants.Seed seed : RoleConstants.SEEDS) {
                if (!roleRepo.existsById(seed.name())) {
                    // tạo role mới
                    roleService.createRole(
                            CreateRoleReq.builder()
                                    .name(seed.name())
                                    .scopeType(seed.scope())
                                    .description(seed.description())
                                    .build(),
                            seeder
                    );
                    log.info("[INIT] Created role: {}", seed.name());
                }

                // luôn sync permission vào role (thêm những cái còn thiếu)
                Set<String> expectedPerms = seed.permissions();

                roleService.addPermissionToRole(
                        seed.name(),
                        UpdateRoleReq.builder()
                                .permissions(expectedPerms)
                                .description(seed.description())
                                .build(),
                        seeder
                );
            }

            // 3. tài khoản quản trị hệ thống
            seedSystemAdmin(accountRepo, roleRepo, accountRoleRepo);
        };
    }

    private void seedSystemAdmin(AccountRepo accountRepo, RoleRepo roleRepo, AccountRoleRepo accountRoleRepo) {
        if (accountRepo.existsByEmail(adminEmail)) return;
        if (adminPassword.isBlank()) {
            log.warn("[INIT] ADMIN_PASSWORD is not set, skip creating the system admin account");
            return;
        }
        Account account = accountRepo.save(Account.builder()
                .fullName("ADMIN")
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .accountStatus(StatusConstants.Account.ACTIVE)
                .build());
        Role role = roleRepo.findById(RoleConstants.SYSTEM_ADMIN)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        accountRoleRepo.save(AccountRole.builder()
                .accountId(account.getAccountId())
                .roleName(role.getName())
                .build());
        log.info("[INIT] Created system admin account");
    }
}
