package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AccountRes {
    Long accountId;
    String email;
    String phoneNumber;
    String fullName;
    String avatarPath;
    String avatarUrl;
    Integer accountStatus;
    String lockReason;
    LocalDateTime lockedAt;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    List<RoleRes> roles;
}
