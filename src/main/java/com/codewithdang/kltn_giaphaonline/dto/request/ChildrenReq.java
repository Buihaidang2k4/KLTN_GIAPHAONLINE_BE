package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/** Thêm nhiều con một lượt cho cùng một cha mẹ. */
public record ChildrenReq(Long partnerId, @NotEmpty @Size(max = 20) List<@Valid Child> children) {

    public record Child(@NotBlank String fullName,
                        @NotNull @Min(1) @Max(3) Integer gender,
                        LocalDate birthDate,
                        @Min(1) Long birthOrder,
                        @Min(1) @Max(3) Integer lifeStatus,
                        @Min(4) @Max(5) Integer childType) {
    }
}
