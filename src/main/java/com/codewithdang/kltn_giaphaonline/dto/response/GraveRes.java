package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.LocalDate;

/** @param memorialDate ngày giỗ âm lịch dạng {@code ngày/tháng}, {@code null} nếu chưa có ngày mất */
public record GraveRes(Long personId, String fullName, Long generation, LocalDate deathDate, String memorialDate,
                       String location, Double latitude, Double longitude, String imageUrl) {
}
