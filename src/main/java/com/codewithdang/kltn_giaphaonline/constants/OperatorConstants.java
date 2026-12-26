package com.codewithdang.kltn_giaphaonline.constants;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Loại thao tác khai báo ở {@code @OperatorAction}, ghép vào mã hành động của nhật ký. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OperatorConstants {

    public static final String CREATE = "CREATE";
    public static final String READ = "READ";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";
    public static final String CANCEL = "CANCEL";
    public static final String IMPORT = "IMPORT";
    public static final String VOID = "VOID";
    public static final String DOWNLOAD = "DOWNLOAD";
    public static final String SYNC = "SYNC";
    public static final String EXPORT = "EXPORT";
}
