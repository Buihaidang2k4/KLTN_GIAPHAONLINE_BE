package com.codewithdang.kltn_giaphaonline.service.dashboard;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.response.DashboardRes;
import com.codewithdang.kltn_giaphaonline.dto.response.DashboardSystemRes;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.query.DashboardQueryMapper;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DashboardServiceImpl implements DashboardService {

    /** Biểu đồ tăng trưởng hiển thị 12 tháng gần nhất. */
    static int GROWTH_MONTHS = 12;

    DashboardQueryMapper dashboardQueryMapper;
    FamilyAccessGuard familyAccessGuard;

    /**
     * Thống kê cho trang tổng quan của một dòng họ. Chỉ thành viên của dòng họ được xem.
     */
    @Override
    @Transactional(readOnly = true)
    public DashboardRes getDataDashboardUser(Long familyId) {
        familyAccessGuard.requireMember(familyId);

        DashboardRes summary = dashboardQueryMapper.selectFamilySummary(familyId);
        if (summary == null) {
            throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);
        }
        summary.setGenerationStats(dashboardQueryMapper.selectGenerationStats(familyId));
        summary.setBirthdays(dashboardQueryMapper.selectBirthdays(familyId, LocalDate.now().getMonthValue()));
        return summary;
    }

    /**
     * Thống kê toàn hệ thống: các chỉ số tổng, tăng trưởng tài khoản và doanh thu theo tháng.
     * Quyền truy cập được chặn ở controller ({@code SYS_DASHBOARD_VIEW}).
     */
    @Override
    @Transactional(readOnly = true)
    public DashboardSystemRes getDataDashboardSystem(List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_DASHBOARD_VIEW), true);

        LocalDateTime from = LocalDate.now().minusMonths(GROWTH_MONTHS).withDayOfMonth(1).atStartOfDay();

        DashboardSystemRes summary = dashboardQueryMapper.selectSystemSummary();
        summary.setAccountGrowth(dashboardQueryMapper.selectAccountGrowth(from));
        summary.setRevenueGrowth(dashboardQueryMapper.selectRevenueGrowth(
                from.atZone(ZoneId.systemDefault()).toInstant()));
        return summary;
    }
}
