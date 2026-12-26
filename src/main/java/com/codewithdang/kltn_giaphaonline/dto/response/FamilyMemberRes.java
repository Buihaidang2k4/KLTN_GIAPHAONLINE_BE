package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class FamilyMemberRes {
    Long familyId;
    Long accountId;
    String fullName;
    String email;
    String roleName;
    Integer status;
    Instant joinedAt;
    Instant removedAt;
    Instant createdAt;
    Instant updatedAt;
}
