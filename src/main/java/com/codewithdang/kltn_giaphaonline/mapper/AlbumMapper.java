package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.AlbumReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AlbumRes;
import com.codewithdang.kltn_giaphaonline.entity.Album;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    Album toEntity(AlbumReq req);

    AlbumRes toRes(Album album);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(AlbumReq req, @MappingTarget Album entity);
}
