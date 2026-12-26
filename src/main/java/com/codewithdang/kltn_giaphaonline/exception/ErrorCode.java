package com.codewithdang.kltn_giaphaonline.exception;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class ErrorCode {
    // --- SYSTEM & AUTHENTICATION (9000 - 9999) ---
    public static final ErrorCode UNCATEGORIZED_EXCEPTION = new ErrorCode("UNCATEGORIZED_EXCEPTION", 9999, "Unexpected system error", INTERNAL_SERVER_ERROR);
    public static final ErrorCode INVALID_KEY = new ErrorCode("INVALID_KEY", 9000, "Invalid message key", BAD_REQUEST);
    public static final ErrorCode UNAUTHENTICATED = new ErrorCode("UNAUTHENTICATED", 9001, "Unauthenticated", HttpStatus.UNAUTHORIZED);
    public static final ErrorCode UNAUTHORIZED = new ErrorCode("UNAUTHORIZED", 9002, "You do not have permission to access this resource", FORBIDDEN);
    public static final ErrorCode TOKEN_EXPIRED = new ErrorCode("TOKEN_EXPIRED", 9003, "Token has expired", UNAUTHORIZED.getStatusCode());
    public static final ErrorCode TOKEN_REVOKED = new ErrorCode("TOKEN_REVOKED", 9004, "Token has been revoked or is no longer valid", HttpStatus.UNAUTHORIZED);
    public static final ErrorCode ROLE_NOT_ALLOWED = new ErrorCode("ROLE_NOT_ALLOWED", 9005, "Your role is not allowed to perform this action", FORBIDDEN);
    public static final ErrorCode DATABASE_ERROR = new ErrorCode("DATABASE_ERROR", 9006, "Token blacklist check failed", INTERNAL_SERVER_ERROR);
    public static final ErrorCode REFRESH_TOKEN_NOT_EXIST_IN_COOKIES = new ErrorCode("REFRESH_TOKEN_NOT_EXIST_IN_COOKIES", 9007, "Refresh token is missing in cookies", BAD_REQUEST);
    public static final ErrorCode REFRESH_TOKEN_NOT_FOUND = new ErrorCode("REFRESH_TOKEN_NOT_FOUND", 9007, "Refresh token is missing in cookies", BAD_REQUEST); // account
    public static final ErrorCode ACCOUNT_EXISTED = new ErrorCode("ACCOUNT_EXISTED", 1001, "Account already exists", BAD_REQUEST);
    public static final ErrorCode ACCOUNT_NOT_EXISTED = new ErrorCode("ACCOUNT_NOT_EXISTED", 1002, "Account not existed", HttpStatus.NOT_FOUND);
    public static final ErrorCode PASSWORD_NOT_MATCH = new ErrorCode("PASSWORD_NOT_MATCH", 1003, "Password does not match", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_CANNOT_UPDATE_STATUS = new ErrorCode("ACCOUNT_CANNOT_UPDATE_STATUS", 1004, "Invalid account status update.", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_NOT_ACTIVE = new ErrorCode("ACCOUNT_NOT_ACTIVE", 1005, "Account is currently not active.", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_VERIFICATION_TOKEN_NOT_FOUND = new ErrorCode("ACCOUNT_VERIFICATION_TOKEN_NOT_FOUND", 1006, "Verification token not found.", HttpStatus.NOT_FOUND);
    public static final ErrorCode ACCOUNT_VERIFICATION_TOKEN_ALREADY_USED = new ErrorCode("ACCOUNT_VERIFICATION_TOKEN_ALREADY_USED", 1007, "This token has already been used.", HttpStatus.CONFLICT);
    public static final ErrorCode ACCOUNT_VERIFICATION_TOKEN_EXPIRED = new ErrorCode("ACCOUNT_VERIFICATION_TOKEN_EXPIRED", 1008, "Verification token has expired.", HttpStatus.GONE);
    public static final ErrorCode ACCOUNT_ALREADY_VERIFIED = new ErrorCode("ACCOUNT_ALREADY_VERIFIED", 1009, "Account is already verified. Please login.", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_STATUS_IS_NOT_DELETE = new ErrorCode("ACCOUNT_STATUS_IS_NOT_DELETE", 1010, "The account status is not DELETED.", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_STATUS_IS_NOT_ACTIVE = new ErrorCode("ACCOUNT_STATUS_IS_NOT_ACTIVE", 1011, "The account status is not ACTIVE.", HttpStatus.BAD_REQUEST);
    public static final ErrorCode PHONE_NUMBER_ALREADY_EXISTS = new ErrorCode("PHONE_NUMBER_ALREADY_EXISTS", 1012, "Phone number is already registered", HttpStatus.BAD_REQUEST); // role
    public static final ErrorCode RESET_IDENTITY_MISMATCH = new ErrorCode("RESET_IDENTITY_MISMATCH", 1013, "Email or phone number does not match", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_EXISTED = new ErrorCode("ROLE_EXISTED", 1100, "Role existed", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_NOT_EXISTED = new ErrorCode("ROLE_NOT_EXISTED", 1101, "Role is not existed", HttpStatus.NOT_FOUND);
    public static final ErrorCode ROLE_IS_ALREADY_USED = new ErrorCode("ROLE_IS_ALREADY_USED", 1102, "Role is used by account", HttpStatus.CONFLICT);
    public static final ErrorCode ROLE_IS_ALREADY_IN_ACCOUNT = new ErrorCode("ROLE_IS_ALREADY_IN_ACCOUNT", 1103, "Role is already assigned to the account", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_NOT_ASSIGNED_TO_ACCOUNT = new ErrorCode("ROLE_NOT_ASSIGNED_TO_ACCOUNT", 1104, "Role is not assigned to the account", HttpStatus.BAD_REQUEST);
    public static final ErrorCode PERMISSION_NOT_ASSIGNED_TO_ROLE = new ErrorCode("PERMISSION_NOT_ASSIGNED_TO_ROLE", 1105, "The specified permission is not assigned to this role", HttpStatus.BAD_REQUEST);
    public static final ErrorCode SCOPE_TYPE_IS_NULL = new ErrorCode("SCOPE_TYPE_IS_NULL", 1106, "Scope Type is null", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_PERMISSION_SCOPE_MISMATCH = new ErrorCode("ROLE_PERMISSION_SCOPE_MISMATCH", 1107, "ROLE mis match with PERMISSION by SCOPE_TYPE", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_IS_NOT_WITHIN_THE_SCOPE_OF_THE_GENEALOGY = new ErrorCode("ROLE_IS_NOT_WITHIN_THE_SCOPE_OF_THE_GENEALOGY", 1108, "Role is not within THE_SCOPE", HttpStatus.BAD_REQUEST);
    public static final ErrorCode CANNOT_UPDATE_YOUR_OWN_ROLE = new ErrorCode("CANNOT_UPDATE_YOUR_OWN_ROLE", 1109, "Cannot update your own role", HttpStatus.BAD_REQUEST); // permission
    public static final ErrorCode PERMISSION_EXISTED = new ErrorCode("PERMISSION_EXISTED", 1200, "Permission existed", HttpStatus.BAD_REQUEST);
    public static final ErrorCode PERMISSION_NOT_EXISTED = new ErrorCode("PERMISSION_NOT_EXISTED", 1201, "Permission does not exist", HttpStatus.NOT_FOUND);
    public static final ErrorCode PERMISSION_IS_ALREADY_USED = new ErrorCode("PERMISSION_IS_ALREADY_USED", 1202, "Permission is used by role", HttpStatus.CONFLICT); // minio 
    public static final ErrorCode INVALID_FILE_TYPE = new ErrorCode("INVALID_FILE_TYPE", 1306, "Only image files are allowed (jpg, png, jpeg)", HttpStatus.BAD_REQUEST);
    public static final ErrorCode FILE_TOO_LARGE = new ErrorCode("FILE_TOO_LARGE", 1307, "File size must not exceed 5MB", HttpStatus.BAD_REQUEST);
    public static final ErrorCode INVALID_VIDEO_TYPE = new ErrorCode("INVALID_VIDEO_TYPE", 1308, "Only video files are allowed (mp4, mkv, avi)", HttpStatus.BAD_REQUEST);
    public static final ErrorCode VIDEO_TOO_LARGE = new ErrorCode("VIDEO_TOO_LARGE", 1309, "Video size must not exceed 100MB", HttpStatus.BAD_REQUEST);
    public static final ErrorCode INVALID_DOCUMENT_TYPE = new ErrorCode("INVALID_DOCUMENT_TYPE", 1310, "Only document files are allowed (pdf, doc, docx, txt)", BAD_REQUEST);
    public static final ErrorCode INVALID_LINK_URL = new ErrorCode("INVALID_LINK_URL", 1311, "Invalid link is null", HttpStatus.BAD_REQUEST);
    public static final ErrorCode INVALID_URL_FORMAT = new ErrorCode("INVALID_URL_FORMAT", 1312, "Invalid URL format or is null", HttpStatus.BAD_REQUEST);
    public static final ErrorCode URL_TOO_LONG = new ErrorCode("URL_TOO_LONG", 1313, "URL too long", HttpStatus.BAD_REQUEST); // audit
    public static final ErrorCode ACTION_IS_EMPTY = new ErrorCode("ACTION_IS_EMPTY", 1500, "Audit action must not be blank", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ENTITY_TYPE_IS_EMPTY = new ErrorCode("ENTITY_TYPE_IS_EMPTY", 1501, "Audit entityType must not be blank", HttpStatus.BAD_REQUEST); // article
    public static final ErrorCode ARTICLE_NOT_EXISTED = new ErrorCode("ARTICLE_NOT_EXISTED", 1600, "Article not found", HttpStatus.NOT_FOUND);
    public static final ErrorCode ARTICLE_CATEGORY_EXISTED = new ErrorCode("ARTICLE_CATEGORY_EXISTED", 1601, "Article existed", BAD_REQUEST);
    public static final ErrorCode ARTICLE_CATEGORY_SLUG_EXISTED = new ErrorCode("ARTICLE_CATEGORY_SLUG_EXISTED", 1602, "Article slug existed", BAD_REQUEST);
    public static final ErrorCode ARTICLE_CATEGORY_ALREADY_HAS_ARTICLES = new ErrorCode("ARTICLE_CATEGORY_ALREADY_HAS_ARTICLES", 1603, "Article category already has articles cannot deleted", BAD_REQUEST);
    public static final ErrorCode ARTICLE_CATEGORY_NOT_EXISTED = new ErrorCode("ARTICLE_CATEGORY_NOT_EXISTED", 1604, "Article category not found", HttpStatus.NOT_FOUND); // family
    public static final ErrorCode FAMILY_NOT_EXISTED = new ErrorCode("FAMILY_NOT_EXISTED", 1700, "Family not found", HttpStatus.NOT_FOUND);
    public static final ErrorCode ACCOUNT_ACCESS_DENIED = new ErrorCode("ACCOUNT_ACCESS_DENIED", 1701, "Account is not owner family", BAD_REQUEST);
    public static final ErrorCode YOU_ARE_NOT_A_MEMBER_OF_THE_FAMILY = new ErrorCode("YOU_ARE_NOT_A_MEMBER_OF_THE_FAMILY", 1702, "You are not a member of this Family", HttpStatus.BAD_REQUEST);
    public static final ErrorCode FAMILY_ROLE_IS_NOT_AUTHORITY = new ErrorCode("FAMILY_ROLE_IS_NOT_AUTHORITY", 1703, "Family role is not authority", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ROLE_ALREADY_ASSIGNED_TO_MEMBER = new ErrorCode("ROLE_ALREADY_ASSIGNED_TO_MEMBER", 1704, "Role is already assigned to member", HttpStatus.BAD_REQUEST);
    public static final ErrorCode ACCOUNT_FAMILY_NO_PERMISSION = new ErrorCode("ACCOUNT_FAMILY_NO_PERMISSION", 1705, "No permission in this family", BAD_REQUEST); // ceremony
    public static final ErrorCode CEREMONY_NOT_EXISTED = new ErrorCode("CEREMONY_NOT_EXISTED", 1800, "Ceremony is not found", HttpStatus.NOT_FOUND); // family_invitation
    public static final ErrorCode THIS_MEMBER_HAS_ALREADY_RECEIVED_AN_INVITATION = new ErrorCode("THIS_MEMBER_HAS_ALREADY_RECEIVED_AN_INVITATION", 1900, "This member has already received an invitation", BAD_REQUEST);
    public static final ErrorCode CANNOT_INVITE_YOURSELF = new ErrorCode("CANNOT_INVITE_YOURSELF", 1901, "You cannot invite yourself", BAD_REQUEST);
    public static final ErrorCode FAMILY_INVITATION_NOT_EXISTED = new ErrorCode("FAMILY_INVITATION_NOT_EXISTED", 1902, "Invitation not found", NOT_FOUND);
    public static final ErrorCode INVITATION_ALREADY_HANDLED = new ErrorCode("INVITATION_ALREADY_HANDLED", 1903, "Invitation already handled and status is not PENDING", BAD_REQUEST);
    public static final ErrorCode INVITATION_EXPIRED = new ErrorCode("INVITATION_EXPIRED", 1904, "Invitation expired", HttpStatus.BAD_REQUEST);
    public static final ErrorCode INVALID_INVITATION_RECIPIENT = new ErrorCode("INVALID_INVITATION_RECIPIENT", 1905, "The current account's email does not match the invitation's recipient email.", HttpStatus.BAD_REQUEST); // family_member
    public static final ErrorCode THIS_ACCOUNT_IS_ALREADY_A_MEMBER_OF_THE_FAMILY = new ErrorCode("THIS_ACCOUNT_IS_ALREADY_A_MEMBER_OF_THE_FAMILY", 2000, "This account is already a member of the family", BAD_REQUEST);
    public static final ErrorCode FAMILY_MEMBER_STATUS_NOT_ACTIVE = new ErrorCode("FAMILY_MEMBER_STATUS_NOT_ACTIVE", 2001, "Family member status is not active", HttpStatus.BAD_REQUEST);
    public static final ErrorCode FAMILY_MEMBER_NOT_EXISTED = new ErrorCode("FAMILY_MEMBER_NOT_EXISTED", 2002, "Family member is not existed", HttpStatus.NOT_FOUND);
    public static final ErrorCode CANNOT_REMOVE_YOURSELF = new ErrorCode("CANNOT_REMOVE_YOURSELF", 2003, "You cannot remove yourself", HttpStatus.BAD_REQUEST); // notification
    public static final ErrorCode NOTIFICATION_NOT_EXISTED = new ErrorCode("NOTIFICATION_NOT_EXISTED", 2100, "Notification not found", HttpStatus.NOT_FOUND);
    public static final ErrorCode NOTIFICATION_IS_EXISTED = new ErrorCode("NOTIFICATION_IS_EXISTED", 2101, "Notification is existed", BAD_REQUEST); // CEREMONY_TIMELINE
    public static final ErrorCode CEREMONY_TIMELINE_NOT_EXISTED = new ErrorCode("CEREMONY_TIMELINE_NOT_EXISTED", 2200, "The ceremonial milestone does not exist.", NOT_FOUND);
    public static final ErrorCode CEREMONY_TIMELINE_PREPARATION_NOT_EXISTED = new ErrorCode("CEREMONY_TIMELINE_PREPARATION_NOT_EXISTED", 2201, "The prepared item does not exist.", NOT_FOUND); // FAMILY_POST_CATEGORY
    public static final ErrorCode FAMILY_POST_CATEGORY_NOT_EXISTED = new ErrorCode("FAMILY_POST_CATEGORY_NOT_EXISTED", 2300, "Family post category not existed", NOT_FOUND);
    public static final ErrorCode FAMILY_POST_CATEGORY_IS_EXISTED = new ErrorCode("FAMILY_POST_CATEGORY_IS_EXISTED", 2301, "Family post category is existed", BAD_REQUEST);
    public static final ErrorCode FAMILY_POST_NOT_IN_FAMILY = new ErrorCode("FAMILY_POST_NOT_IN_FAMILY", 2302, "Family post category related to the family", BAD_REQUEST);
    public static final ErrorCode FAMILY_POST_NOT_EXISTED = new ErrorCode("FAMILY_POST_NOT_EXISTED", 2303, "Family post not existed", NOT_FOUND); // FAMILY_EVENT
    public static final ErrorCode FAMILY_EVENT_NOT_EXISTED = new ErrorCode("FAMILY_EVENT_NOT_EXISTED", 2400, "Family event not existed", NOT_FOUND);
    public static final ErrorCode FAMILY_EVENT_IS_EXISTED = new ErrorCode("FAMILY_EVENT_IS_EXISTED", 2401, "Family event is existed", BAD_REQUEST);
    public static final ErrorCode FAMILY_EVENT_NOT_IN_FAMILY = new ErrorCode("FAMILY_EVENT_NOT_IN_FAMILY", 2402, "Family event related to the family", BAD_REQUEST);
    public static final ErrorCode INVALID_CALENDAR_TYPE = new ErrorCode("INVALID_CALENDAR_TYPE", 2403, "Invalid calendar type is null", BAD_REQUEST);
    public static final ErrorCode INVALID_REMINDER_TYPE = new ErrorCode("INVALID_REMINDER_TYPE", 2404, "Invalid reminder type is null", BAD_REQUEST);
    public static final ErrorCode INVALID_DATE_RANGE = new ErrorCode("INVALID_DATE_RANGE", 2405, "Start date must not be after end date", BAD_REQUEST);
    public static final ErrorCode FAMILY_ID_IS_REQUIRED = new ErrorCode("FAMILY_ID_IS_REQUIRED", 2406, "Family id is required", BAD_REQUEST); // forgot-password
    public static final ErrorCode OTP_FORGOT_PASSWORD_NOT_EXISTED = new ErrorCode("OTP_FORGOT_PASSWORD_NOT_EXISTED", 2500, "Otp forgot password not existed", NOT_FOUND);
    public static final ErrorCode OTP_FORGOT_PASSWORD_ALREADY_USED = new ErrorCode("OTP_FORGOT_PASSWORD_ALREADY_USED", 2501, "Otp forgot password already used", BAD_REQUEST);
    public static final ErrorCode OTP_FORGOT_PASSWORD_EXPIRED = new ErrorCode("OTP_FORGOT_PASSWORD_EXPIRED", 2502, "Otp forgot password already expired", BAD_REQUEST);
    public static final ErrorCode OTP_FORGOT_PASSWORD_NOT_VERIFIED = new ErrorCode("OTP_FORGOT_PASSWORD_NOT_VERIFIED", 2503, "Otp forgot password not verified", BAD_REQUEST); // family_achievement
    public static final ErrorCode FAMILY_ACHIEVEMENT_NOT_EXISTED = new ErrorCode("FAMILY_ACHIEVEMENT_NOT_EXISTED", 2600, "Family achievement not found", NOT_FOUND);
    public static final ErrorCode FAMILY_ACHIEVEMENT_NOT_IN_FAMILY = new ErrorCode("FAMILY_ACHIEVEMENT_NOT_IN_FAMILY", 2601, "Achievement does not belong to this family", BAD_REQUEST); // album
    public static final ErrorCode ALBUM_NOT_FOUND = new ErrorCode("ALBUM_NOT_FOUND", 2700, "Album not found", NOT_FOUND);
    public static final ErrorCode ALBUM_IS_EXISTED = new ErrorCode("ALBUM_IS_EXISTED", 2701, "Album is existed", BAD_REQUEST);
    public static final ErrorCode ALBUM_MEDIA_NOT_FOUND = new ErrorCode("ALBUM_MEDIA_NOT_FOUND", 2702, "Album media not found", NOT_FOUND); // sub plan
    public static final ErrorCode SUBSCRIPTION_PLAN_IS_EXISTED = new ErrorCode("SUBSCRIPTION_PLAN_IS_EXISTED", 2800, "Subscription plan is existed", BAD_REQUEST);
    public static final ErrorCode SUBSCRIPTION_PLAN_NOT_FOUND = new ErrorCode("SUBSCRIPTION_PLAN_NOT_FOUND", 2801, "Subscription plan not found", NOT_FOUND);
    public static final ErrorCode SUBSCRIPTION_PLAN_CODE_IS_EXISTED = new ErrorCode("SUBSCRIPTION_PLAN_CODE_IS_EXISTED", 2802, "Subscription plan code is existed", BAD_REQUEST);
    public static final ErrorCode SUBSCRIPTION_PLAN_NOT_ACTIVE = new ErrorCode("SUBSCRIPTION_PLAN_NOT_ACTIVE", 2803, "Subscription plan is not active", BAD_REQUEST);
    public static final ErrorCode SUBSCRIPTION_PLAN_IN_USE = new ErrorCode("SUBSCRIPTION_PLAN_IN_USE", 2804, "Subscription plan is in use, deactivate it instead of deleting", HttpStatus.CONFLICT); // payment
    public static final ErrorCode PAYMENT_NOT_FOUND = new ErrorCode("PAYMENT_NOT_FOUND", 2900, "Payment not found", NOT_FOUND);
    public static final ErrorCode PAYMENT_ALREADY_EXISTS = new ErrorCode("PAYMENT_ALREADY_EXISTS", 2901, "Payment already exists", BAD_REQUEST);
    public static final ErrorCode PAYMENT_PROVIDER_NOT_SUPPORTED = new ErrorCode("PAYMENT_PROVIDER_NOT_SUPPORTED", 2902, "Payment provider is not supported", BAD_REQUEST);
    public static final ErrorCode PAYMENT_CANNOT_DELETE = new ErrorCode("PAYMENT_CANNOT_DELETE", 2903, "A paid transaction cannot be deleted", HttpStatus.CONFLICT);
    public static final ErrorCode PAYMENT_PLAN_NOT_PURCHASABLE = new ErrorCode("PAYMENT_PLAN_NOT_PURCHASABLE", 2904, "This plan cannot be paid for online", BAD_REQUEST); // family sub
    public static final ErrorCode FAMILY_SUBSCRIPTION_NOT_FOUND = new ErrorCode("FAMILY_SUBSCRIPTION_NOT_FOUND", 3000, "Family subscription not found", NOT_FOUND);
    public static final ErrorCode SUBSCRIPTION_CHANGE_NOT_ALLOWED = new ErrorCode("SUBSCRIPTION_CHANGE_NOT_ALLOWED", 3001, "The current lifetime plan cannot be changed to this plan", BAD_REQUEST);
    public static final ErrorCode PERSON_QUOTA_EXCEEDED = new ErrorCode("PERSON_QUOTA_EXCEEDED", 3002, "The current plan does not allow more people in the family tree", BAD_REQUEST);
    public static final ErrorCode ADMIN_QUOTA_EXCEEDED = new ErrorCode("ADMIN_QUOTA_EXCEEDED", 3003, "The current plan does not allow more family administrators", BAD_REQUEST);
    public static final ErrorCode STORAGE_QUOTA_EXCEEDED = new ErrorCode("STORAGE_QUOTA_EXCEEDED", 3004, "The current plan does not have enough storage left", BAD_REQUEST); // family category
    public static final ErrorCode FAMILY_CATEGORY_NOT_EXISTED = new ErrorCode("FAMILY_CATEGORY_NOT_EXISTED", 3100, "Family category not found", NOT_FOUND); // person
    public static final ErrorCode PERSON_NOT_FOUND = new ErrorCode("PERSON_NOT_FOUND", 3200, "Person not found", NOT_FOUND);
    public static final ErrorCode PERSON_RELATIONSHIP_NOT_FOUND = new ErrorCode("PERSON_RELATIONSHIP_NOT_FOUND", 3201, "Person relationship not found", NOT_FOUND);
    public static final ErrorCode PERSON_ALREADY_HAS_FATHER = new ErrorCode("PERSON_ALREADY_HAS_FATHER", 3202, "Person already has a father", BAD_REQUEST);
    public static final ErrorCode PERSON_MUST_BE_MALE_TO_ADD_ROOT = new ErrorCode("PERSON_MUST_BE_MALE_TO_ADD_ROOT", 3203, "Only male person can add a parent as root", BAD_REQUEST);
    public static final ErrorCode PERSON_HAS_CHILDREN_CANNOT_DELETE = new ErrorCode("PERSON_HAS_CHILDREN_CANNOT_DELETE", 3204, "Cannot delete person who has children", BAD_REQUEST);
    public static final ErrorCode INVALID_PARENT = new ErrorCode("INVALID_PARENT", 3205, "The selected parent is not valid for this person", BAD_REQUEST);
    public static final ErrorCode INVALID_RELATIONSHIP = new ErrorCode("INVALID_RELATIONSHIP", 3206, "The relationship is not valid or already exists", BAD_REQUEST); // feedback
    public static final ErrorCode FEEDBACK_NOT_FOUND = new ErrorCode("FEEDBACK_NOT_FOUND", 3300, "Feedback not found", NOT_FOUND);
    public static final ErrorCode FEEDBACK_IS_EXISTED = new ErrorCode("FEEDBACK_IS_EXISTED", 3301, "Feedback is existed", BAD_REQUEST); // resouce
    public static final ErrorCode FUND_NOT_FOUND = new ErrorCode("FUND_NOT_FOUND", 3500, "Fund entry not found", NOT_FOUND);
    public static final ErrorCode GRAVE_EMPTY = new ErrorCode("GRAVE_EMPTY", 3600, "Enter a location note or pin the grave on the map", BAD_REQUEST); // grave
    public static final ErrorCode RESOURCE_NOT_FOUND = new ErrorCode("RESOURCE_NOT_FOUND", 3400, "Resource not found", NOT_FOUND);

    private static final Map<String, ErrorCode> BY_NAME = new HashMap<>();

    final String key;
    final int code;
    final String message;
    final HttpStatusCode statusCode;

    private ErrorCode(String key, int code, String message, HttpStatusCode statusCode) {
        this.key = key;
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public static final ErrorCode TRASH_NOT_FOUND = new ErrorCode("TRASH_NOT_FOUND", 3290, "Trash not found", NOT_FOUND);
    public static final ErrorCode SHARE_INVALID = new ErrorCode("SHARE_INVALID", 3291, "Share invalid", NOT_FOUND);
    public static final ErrorCode IMPORT_INVALID = new ErrorCode("IMPORT_INVALID", 3292, "Import invalid", BAD_REQUEST);
    public static final ErrorCode MEMORIAL_INVALID = new ErrorCode("MEMORIAL_INVALID", 3293, "Memorial invalid", BAD_REQUEST);
    public static final ErrorCode PROPOSAL_INVALID = new ErrorCode("PROPOSAL_INVALID", 3294, "Proposal invalid", BAD_REQUEST);

    public static final ErrorCode PERSON_NAME_REQUIRED = new ErrorCode("PERSON_NAME_REQUIRED", 3295, "Person name required", BAD_REQUEST);
    public static final ErrorCode MEDIA_NOT_FOUND = new ErrorCode("MEDIA_NOT_FOUND", 3296, "Media not found", NOT_FOUND);
    public static final ErrorCode MEMORIAL_NOT_FOUND = new ErrorCode("MEMORIAL_NOT_FOUND", 3297, "Memorial not found", NOT_FOUND);
    public static final ErrorCode PROPOSAL_NOT_FOUND = new ErrorCode("PROPOSAL_NOT_FOUND", 3298, "Proposal not found", NOT_FOUND);

    static {
        // Gom mọi hằng số khai báo ở trên để tra theo tên
        for (Field field : ErrorCode.class.getFields()) {
            if (field.getType() != ErrorCode.class) continue;
            try {
                ErrorCode errorCode = (ErrorCode) field.get(null);
                BY_NAME.put(errorCode.key, errorCode);
            } catch (IllegalAccessException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    /** Tên hằng số, dùng làm khoá thông điệp {@code error.<tên>}. */
    public String name() {
        return key;
    }

    public static ErrorCode valueOf(String name) {
        ErrorCode errorCode = BY_NAME.get(name);
        if (errorCode == null) throw new IllegalArgumentException("Unknown error code: " + name);
        return errorCode;
    }

    public static Collection<ErrorCode> values() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }
}
