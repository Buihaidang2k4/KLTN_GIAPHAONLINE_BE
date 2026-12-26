package com.codewithdang.kltn_giaphaonline.utils;

public final class Texts {
    private Texts() {
    }

    public static String cut(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
