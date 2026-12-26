package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Một dòng trong tệp nhập. {@code ref} là mã tạm; mã cha, mẹ, vợ/chồng trỏ tới mã tạm khác trong tệp. */
public record ImportPersonReq(
        @NotBlank @Size(max = 50) String ref,
        @NotBlank @Size(max = 250) String fullName,
        @Min(1) @Max(3) Integer gender,
        LocalDate birthDate,
        LocalDate deathDate,
        String fatherRef,
        String motherRef,
        String spouseRef) {
}
