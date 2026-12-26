package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.dto.response.InviteInvitationMemberRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyInvitation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FamilyInvitationMapper {

    @Mapping(target = "inviteLink", ignore = true)
    @Mapping(target = "familyName", source = "familyName")
    @Mapping(target = "invitedByEmail", source = "invitedByEmail")
    InviteInvitationMemberRes toRes(FamilyInvitation invitation, String familyName, String invitedByEmail);
}
