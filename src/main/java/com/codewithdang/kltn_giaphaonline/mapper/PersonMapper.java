package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.PersonReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PersonRes;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    /** Cha/mẹ do service gán sau khi kiểm tra hợp lệ, không lấy thẳng từ request. */
    @Mapping(target = "motherId", ignore = true)
    Person toEntity(PersonReq req);

    PersonRes toRes(Person person);
}
