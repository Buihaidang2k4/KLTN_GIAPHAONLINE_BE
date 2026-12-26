package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.LocalDate;

/** Hồ sơ rút gọn để tìm và nhận ra người cần tra. */
public record KinshipPersonRes(Long personId, String fullName, Long generation, Integer gender,
                               LocalDate birthDate, LocalDate deathDate, Integer lifeStatus, String originPlace,
                               Long fatherId, Long motherId, String avatarUrl) {
}
