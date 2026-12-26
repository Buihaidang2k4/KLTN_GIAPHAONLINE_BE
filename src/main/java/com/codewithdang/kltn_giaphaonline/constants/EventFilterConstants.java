package com.codewithdang.kltn_giaphaonline.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Giá trị tham số {@code option} khi lọc sự kiện. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EventFilterConstants {

    public static final String ALL = "ALL";
    public static final String UPCOMING = "UPCOMING";   // trong 30 ngày tới
}
