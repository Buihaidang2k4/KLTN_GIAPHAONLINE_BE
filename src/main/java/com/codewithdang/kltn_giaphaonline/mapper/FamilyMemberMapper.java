package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyMemberRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FamilyMemberMapper {

    @Mapping(target = "familyId", source = "member.familyId")
    @Mapping(target = "accountId", source = "member.accountId")
    @Mapping(target = "status", source = "member.status")
    @Mapping(target = "createdAt", source = "member.createdAt")
    @Mapping(target = "updatedAt", source = "member.updatedAt")
    @Mapping(target = "fullName", source = "account.fullName")
    @Mapping(target = "email", source = "account.email")
    FamilyMemberRes toRes(FamilyMember member, Account account);
}
