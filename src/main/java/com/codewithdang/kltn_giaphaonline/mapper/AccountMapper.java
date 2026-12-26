package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.dto.response.FamilyRes;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.ChangePasswordAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountDetailsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountRes;
import com.codewithdang.kltn_giaphaonline.dto.response.RegisterRes;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import org.mapstruct.*;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    Account toEntity(CreateAccountReq req);

    @Mapping(target = "roles", source = "roles")
    AccountRes toRes(Account account, List<RoleRes> roles);

    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "families", source = "families")
    AccountDetailsRes toDetailsRes(Account account, Set<RoleRes> roles, Set<FamilyRes> families);

    RegisterRes toRegisterRes(Account account);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Account account, ChangePasswordAccountReq req);
}
