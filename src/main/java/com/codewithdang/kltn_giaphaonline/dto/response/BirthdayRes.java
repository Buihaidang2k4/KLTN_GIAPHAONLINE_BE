package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BirthdayRes {
    private Long personId;
    private String fullName;
    private LocalDate birthDate;
}
