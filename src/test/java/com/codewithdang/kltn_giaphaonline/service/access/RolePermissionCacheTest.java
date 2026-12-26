package com.codewithdang.kltn_giaphaonline.service.access;

import com.codewithdang.kltn_giaphaonline.entity.RolePermission;
import com.codewithdang.kltn_giaphaonline.repository.RolePermissionRepo;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RolePermissionCacheTest {

    private final RolePermissionRepo repo = mock(RolePermissionRepo.class);
    private final Clock clock = mock(Clock.class);
    private final RolePermissionCache cache = new RolePermissionCache(repo, clock);
    private final Instant start = Instant.parse("2026-01-01T00:00:00Z");

    private static RolePermission link(String permission) {
        return RolePermission.builder().roleName("MOD").permissionName(permission).build();
    }

    @Test
    void readsOnceUntilEvicted() {
        when(clock.instant()).thenReturn(start);
        when(repo.findByRoleName("MOD")).thenReturn(List.of(link("A")), List.of(link("B")));

        assertThat(cache.permissionsOf("MOD")).containsExactly("A");
        assertThat(cache.permissionsOf("MOD")).containsExactly("A");
        verify(repo, times(1)).findByRoleName("MOD");

        cache.evict("MOD");
        assertThat(cache.permissionsOf("MOD")).containsExactly("B");
    }

    @Test
    void reloadsAfterTheTimeToLive() {
        when(clock.instant()).thenReturn(start, start.plus(RolePermissionCache.TTL));
        when(repo.findByRoleName("MOD")).thenReturn(List.of(link("A")), List.of());

        assertThat(cache.permissionsOf("MOD")).containsExactly("A");
        assertThat(cache.permissionsOf("MOD")).isEmpty();
    }
}
