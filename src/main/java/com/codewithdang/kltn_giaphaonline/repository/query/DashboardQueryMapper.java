package com.codewithdang.kltn_giaphaonline.repository.query;

import com.codewithdang.kltn_giaphaonline.dto.response.BirthdayRes;
import com.codewithdang.kltn_giaphaonline.dto.response.DashboardRes;
import com.codewithdang.kltn_giaphaonline.dto.response.GenerationStatRes;
import com.codewithdang.kltn_giaphaonline.dto.response.DashboardSystemRes;
import com.codewithdang.kltn_giaphaonline.dto.response.MonthlyStatRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Các query tổng hợp cho trang thống kê. SQL nằm tại {@code resources/mybatis/DashboardQueryMapper.xml}.
 */
@Mapper
public interface DashboardQueryMapper {

    /** Toàn bộ chỉ số tổng của hệ thống trong một lần truy vấn (chưa gồm biểu đồ tăng trưởng). */
    DashboardSystemRes selectSystemSummary();

    /** Số tài khoản tạo mới theo tháng kể từ {@code from}. */
    List<MonthlyStatRes> selectAccountGrowth(@Param("from") LocalDateTime from);

    /** Doanh thu giao dịch thành công theo tháng kể từ {@code from}. */
    List<MonthlyStatRes> selectRevenueGrowth(@Param("from") Instant from);

    /** Chỉ số của một dòng họ kèm gói dịch vụ đang dùng; {@code null} nếu dòng họ không tồn tại. */
    DashboardRes selectFamilySummary(@Param("familyId") Long familyId);

    /** Số người theo từng đời, đời nhỏ trước. */
    List<GenerationStatRes> selectGenerationStats(@Param("familyId") Long familyId);

    /** Người còn sống sinh trong tháng {@code month}, xếp theo ngày. */
    List<BirthdayRes> selectBirthdays(@Param("familyId") Long familyId, @Param("month") int month);
}
