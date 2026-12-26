package com.codewithdang.kltn_giaphaonline.service.access;

import com.codewithdang.kltn_giaphaonline.entity.RolePermission;
import com.codewithdang.kltn_giaphaonline.repository.RolePermissionRepo;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Quyền của từng vai trò, đọc từ CSDL và giữ trong bộ nhớ.
 *
 * <p>Nơi sửa {@code role_permissions} phải gọi {@link #evict}. Thời hạn {@link #TTL} là phương án dự phòng
 * khi dữ liệu bị sửa thẳng trong CSDL hoặc bởi một instance khác của ứng dụng.</p>
 */
@Component
public class RolePermissionCache {

    static final Duration TTL = Duration.ofMinutes(5);

    private final RolePermissionRepo rolePermissionRepo;
    private final Clock clock;
    private final Map<String, Entry> cache = new ConcurrentHashMap<>();

    private record Entry(Set<String> permissions, Instant expiresAt) {
    }

    @Autowired
    public RolePermissionCache(RolePermissionRepo rolePermissionRepo) {
        this(rolePermissionRepo, Clock.systemUTC());
    }

    RolePermissionCache(RolePermissionRepo rolePermissionRepo, Clock clock) {
        this.rolePermissionRepo = rolePermissionRepo;
        this.clock = clock;
    }

    /** Tên các quyền của vai trò; vai trò không tồn tại trả về rỗng. */
    public Set<String> permissionsOf(String roleName) {
        Instant now = clock.instant();
        return cache.compute(roleName, (name, entry) -> entry != null && now.isBefore(entry.expiresAt())
                ? entry
                : new Entry(load(name), now.plus(TTL))).permissions();
    }

    /** Bỏ bản đệm của vai trò sau khi transaction hiện tại commit (hoặc ngay nếu không có transaction). */
    public void evict(String roleName) {
        TransactionUtils.afterCommit(() -> cache.remove(roleName));
    }

    private Set<String> load(String roleName) {
        return rolePermissionRepo.findByRoleName(roleName).stream()
                .map(RolePermission::getPermissionName)
                .collect(Collectors.toUnmodifiableSet());
    }
}
