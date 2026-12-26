package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.RolePermission;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionRepo extends JpaRepository<RolePermission, Long> {

    boolean existsByPermissionName(String permissionName);

    boolean existsByPermissionNameAndRoleName(String permissionName, String roleName);

    List<RolePermission> findByRoleName(String roleName);

    List<RolePermission> findByRoleNameIn(Collection<String> roleNames);

    List<RolePermission> findByRoleNameAndPermissionNameIn(String roleName, Set<String> permissionNames);

    @Modifying
    @Query("delete from RolePermission rp where rp.roleName = :roleName")
    void deleteByRoleName(@Param("roleName") String roleName);
}
