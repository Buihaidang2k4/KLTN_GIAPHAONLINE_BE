package com.codewithdang.kltn_giaphaonline.utils;

import lombok.Getter;

@Getter
public class ConstantUtils {
    // minio
    public static final String Avatar = "avatars";
    public static final String Evidence = "evidences";
    public static final String Image = "image";
    public static final String Video = "video";
    public static final String Docs = "docs";
    public static final String Others = "others";
    public static final String VideoThumb = "videoThumb";

    // role
    public static final String FAMILY_ADMIN = "FAMILY_ADMIN";

    // token
    public static final String REFRESH_TOKEN = "refresh_token";
    public static final String ACCESS_TOKEN = "access_token";

    // OTP quên mật khẩu: hạn của mã và của mail chứa mã
    public static final int OTP_TTL_MINUTES = 5;

}
