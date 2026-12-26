package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InviteInvitationMemberRes {
    Long familyInvitationId;
    String familyName;
    String roleName;
    String invitedEmail;
    Long invitedByAccountId;
    String invitedByEmail;
    Integer invitationStatus;
    String inviteToken;
    /** Link đăng ký để người mời tự gửi; chỉ có khi người được mời chưa có tài khoản. */
    String inviteLink;
    String message;
    Instant createdAt;
    Instant expiredAt;
}
