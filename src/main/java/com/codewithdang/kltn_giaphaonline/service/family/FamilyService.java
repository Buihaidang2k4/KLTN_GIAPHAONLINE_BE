package com.codewithdang.kltn_giaphaonline.service.family;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface FamilyService {
    /** Tạo dòng họ cho đúng chủ sở hữu trong {@code req}; chỉ dùng nội bộ (đăng ký, quản trị tạo tài khoản). */
    FamilyRes createFamily(FamilyReq req);

    /** Tạo dòng họ từ yêu cầu HTTP: người thường chỉ tạo được dòng họ cho chính mình. */
    FamilyRes createFamilyByCurrentAccount(FamilyReq req);

    PageResponse<FamilyRes> getFamilies(Pageable pageable, List<RoleDTO> roles);

    FamilyRes getFamilyById(Long familyId);

    void deleteFamilyById(Long familyId);

    PageResponse<FamilyRes> getFamiliesByCurrentAccount(Pageable pageable);
}
