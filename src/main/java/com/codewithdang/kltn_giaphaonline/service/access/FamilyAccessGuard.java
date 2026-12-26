package com.codewithdang.kltn_giaphaonline.service.access;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyMemberRepo;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Điểm kiểm tra quyền theo PHẠM VI TỪNG DÒNG HỌ.
 *
 * <p>Vai trò toàn cục nằm trong JWT chỉ cho biết người dùng là ai, không cho biết họ có quyền
 * gì trên một dòng họ cụ thể. Vì vậy mọi thao tác đọc/ghi dữ liệu thuộc dòng họ đều phải đi qua
 * lớp này, với {@code familyId} lấy từ chính bản ghi trong CSDL (không tin giá trị client gửi lên
 * nếu bản ghi đã thuộc về dòng họ khác).</p>
 */
@Component
@RequiredArgsConstructor
public class FamilyAccessGuard {

    private final FamilyMemberRepo familyMemberRepo;
    private final RolePermissionCache rolePermissionCache;
    private final SecurityUtils securityUtils;

    /**
     * Yêu cầu tài khoản hiện tại là thành viên đang hoạt động của dòng họ.
     *
     * @return bản ghi thành viên, dùng lại được để lấy tài khoản hoặc vai trò
     */
    public FamilyMember requireMember(Long familyId) {
        if (familyId == null) {
            throw new AppException(ErrorCode.FAMILY_ID_IS_REQUIRED);
        }
        Account account = securityUtils.getCurrentAccount();
        return familyMemberRepo
                .findByFamilyIdAndAccountId(familyId, account.getAccountId())
                .filter(member -> member.getStatus() == StatusConstants.FamilyMember.ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
    }

    /**
     * Yêu cầu tài khoản hiện tại là thành viên và vai trò của họ trong dòng họ có quyền tương ứng.
     * Quyền được đọc từ CSDL để khớp với dữ liệu FE dùng khi ẩn/hiện chức năng.
     */
    public FamilyMember require(Long familyId, String permission) {
        FamilyMember member = requireMember(familyId);
        ValidateUtils.checkUserRoleUnauthorized(rolesOf(member), List.of(permission), true);
        return member;
    }

    /** Vai trò của thành viên trong dòng họ có được cấp quyền này không. */

    public boolean hasPermission(FamilyMember member, String permission) {
        return !ValidateUtils.checkUserRoleUnauthorized(rolesOf(member), List.of(permission), false);
    }

    /** Vai trò của thành viên trong đúng dòng họ này, không phải vai trò toàn hệ thống. */
    private List<RoleDTO> rolesOf(FamilyMember member) {
        String role = member.getRoleName();
        return role == null ? List.of() : List.of(new RoleDTO(role, rolePermissionCache.permissionsOf(role)));
    }
}
