package com.codewithdang.kltn_giaphaonline.service.tree.support;

import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Xác định một người trên cây thuộc dòng họ nào, để kiểm tra quyền. */
@Component
@RequiredArgsConstructor
public class PersonFamilyResolver {

    private final FamilyCategoryRepo familyCategoryRepo;

    /** Không xác định được dòng họ thì coi như không có quyền truy cập. */
    public Long familyIdOf(Person person) {
        if (person.getFamilyCategoryId() == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return familyCategoryRepo.findById(person.getFamilyCategoryId())
                .map(FamilyCategory::getFamilyId)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
    }
}
