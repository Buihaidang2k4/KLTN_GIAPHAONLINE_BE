package com.codewithdang.kltn_giaphaonline.constants;

import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailBase;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailFamilyEventReminder;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailInvitationAccount;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailOTP;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailVerifyAccount;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailWelcome;
import com.codewithdang.kltn_giaphaonline.dto.request.email.ResetPasswordEmail;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/** Loại email đi qua outbox: quyết định DTO, hạn gửi mặc định và lịch thử lại. */
/** Loại email đi qua outbox: quyết định DTO, hạn gửi mặc định và lịch thử lại. */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmailType {

    public static final EmailType VERIFY_ACCOUNT = new EmailType("VERIFY_ACCOUNT", EmailVerifyAccount.class, Duration.ofHours(24), false);
    public static final EmailType INVITATION = new EmailType("INVITATION", EmailInvitationAccount.class, Duration.ofHours(24), false);
    public static final EmailType PASSWORD_RESET = new EmailType("PASSWORD_RESET", ResetPasswordEmail.class, Duration.ofMinutes(ConstantUtils.OTP_TTL_MINUTES), true);
    public static final EmailType FAMILY_EVENT_REMINDER = new EmailType("FAMILY_EVENT_REMINDER", EmailFamilyEventReminder.class, Duration.ofHours(24), false);
    public static final EmailType OTP = new EmailType("OTP", EmailOTP.class, Duration.ofMinutes(ConstantUtils.OTP_TTL_MINUTES), true);
    public static final EmailType WELCOME = new EmailType("WELCOME", EmailWelcome.class, Duration.ofHours(24), false);

    private static final List<EmailType> ALL = List.of(VERIFY_ACCOUNT, INVITATION, PASSWORD_RESET, FAMILY_EVENT_REMINDER, OTP, WELCOME);

    /** Tên lưu ở cột {@code email_outbox.email_type}. */
    private final String name;
    private final Class<? extends EmailBase> payloadClass;
    private final Duration timeToLive;
    /** Mail chỉ sống vài phút (OTP) cần lịch thử lại dày hơn. */
    private final boolean shortLived;

    public String name() {
        return name;
    }

    public static EmailType valueOf(String name) {
        return ALL.stream().filter(type -> type.name.equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown email type: " + name));
    }

    public static EmailType of(EmailBase email) {
        return findByClassName(email.getClass().getName())
                .orElseThrow(() -> new IllegalArgumentException("Unsupported email: " + email.getClass().getName()));
    }

    public static Optional<EmailType> findByClassName(String className) {
        return ALL.stream().filter(type -> type.payloadClass.getName().equals(className)).findFirst();
    }
}
