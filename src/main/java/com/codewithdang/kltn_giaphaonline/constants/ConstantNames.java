package com.codewithdang.kltn_giaphaonline.constants;

/** Tên của hằng số theo thứ tự đánh số 1, 2, 3... */
final class ConstantNames {

    private ConstantNames() {
    }

    /** {@code null} hoặc số lạ trả về {@code null}. */
    static String at(Integer value, String... names) {
        return value == null || value < 1 || value > names.length ? null : names[value - 1];
    }
}
