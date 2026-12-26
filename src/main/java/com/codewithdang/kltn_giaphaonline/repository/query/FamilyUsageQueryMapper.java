package com.codewithdang.kltn_giaphaonline.repository.query;

import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionCheckQuotaRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Mức sử dụng tài nguyên của dòng họ, dùng để hiển thị và kiểm tra giới hạn gói dịch vụ.
 */
@Mapper
public interface FamilyUsageQueryMapper {

    /** Số người trên cây, số quản trị viên đang hoạt động và dung lượng (MB) đã dùng. */
    FamilySubscriptionCheckQuotaRes selectUsage(@Param("familyId") Long familyId);

    /** Dung lượng media đã dùng, tính theo byte để so sánh chính xác khi upload. */
    long selectStorageUsedBytes(@Param("familyId") Long familyId);
}
