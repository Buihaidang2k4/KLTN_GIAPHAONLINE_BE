package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.tree.support.PersonFamilyResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Tra người, nhánh và kiểm tra quyền dùng chung cho các tiện ích của cây. */
@Component
@RequiredArgsConstructor
public class TreeExtraAccess {
    private final PersonRepo personRepo;
    private final FamilyCategoryRepo categoryRepo;
    private final PersonFamilyResolver familyResolver;
    private final FamilyAccessGuard guard;

    public record Ctx(Person person, FamilyCategory category, FamilyMember member) {
    }

    public FamilyCategory category(Long categoryId) {
        return categoryRepo.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED));
    }

    /** Người cùng nhánh, sau khi chắc tài khoản hiện tại là thành viên dòng họ. */
    public Ctx member(Long personId) {
        Person person = personRepo.findById(personId)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
        Long familyId = familyResolver.familyIdOf(person);
        return new Ctx(person, category(person.getFamilyCategoryId()), guard.requireMember(familyId));
    }

    public FamilyMember require(FamilyCategory category, String permission) {
        return guard.require(category.getFamilyId(), permission);
    }

    public boolean canWrite(FamilyMember member) {
        return guard.hasPermission(member, PermissionConstants.NODE_WRITE);
    }
}
