package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.*;

/** Toạ độ để trống cả hai nghĩa là bỏ ghim. */
public record GraveReq(
        @DecimalMin(value = "-90", message = "{validation.grave.coordinates}")
        @DecimalMax(value = "90", message = "{validation.grave.coordinates}") Double latitude,
        @DecimalMin(value = "-180", message = "{validation.grave.coordinates}")
        @DecimalMax(value = "180", message = "{validation.grave.coordinates}") Double longitude,
        @Size(max = 255, message = "{validation.grave.location}") String location
) {
}
