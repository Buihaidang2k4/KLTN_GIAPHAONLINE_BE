package com.codewithdang.kltn_giaphaonline.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiPath {

    public static final String PREFIX = "${api.prefix}";

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Auth {
        public static final String BASE = PREFIX + "/auth";
        public static final String LOGIN = "/login";
        public static final String REGISTER = "/register";
        public static final String REGISTER_BY_INVITATION = "/register-by-invitation/{token}";
        public static final String REFRESH_TOKEN = "/refresh-token";
        public static final String INTROSPECT = "/introspect";
        public static final String LOGOUT = "/logout";
        public static final String LOGOUT_ALL = "/logout-all";
        public static final String SESSIONS = "/sessions";
        public static final String VERIFY_ACCOUNT = "/verify-account/{token-verify}";
        public static final String RESEND_TOKEN_VERIFY = "/resend-verification/{email}";
        public static final String RESET_PASSWORD = "/reset-password";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Account {
        public static final String BASE = PREFIX + "/accounts";
        public static final String BY_ID = "/{accountId}";
        public static final String MY_INFO = "/me";
        public static final String CHANGE_PASSWORD = "/{accountId}/password";
        public static final String CHANGE_STATUS_LOCK = "/{accountId}/status";
        public static final String CHANGE_AVATAR = "/avatar";
        public static final String ADD_ROLE = "/roles";
        public static final String REMOVE_ROLE = "/roles";
        public static final String SOFT_DELETE = "/{accountId}";
        public static final String HARD_DELETE = "/{accountId}/permanent";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Album {
        public static final String BASE = PREFIX + "/albums";
        public static final String BY_ID = "/{albumId}";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String MEDIA = "/{albumId}/media";
        public static final String MEDIA_MULTIPLE = "/{albumId}/media/multiple";
        public static final String MEDIA_LINK = "/{albumId}/media/link";
        public static final String MEDIA_DELETE = "/media/{mediaId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ArticleCategory {
        public static final String BASE = PREFIX + "/article-categories";
        public static final String BY_ID = "/{articleCategoryId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Article {
        public static final String BASE = PREFIX + "/articles";
        public static final String BY_ID = "/{articleId}";
        public static final String BY_SLUG = "/slug/{slug}";
        public static final String PUBLISH = "/{articleId}/publish";
        public static final String UNPUBLISH = "/{articleId}/unpublish";
        public static final String TOGGLE_FEATURED = "/{articleId}/toggle-featured";
        public static final String UPLOAD_IMAGE = "/upload-image";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class AuditLog {
        public static final String BASE = PREFIX + "/audit-logs";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String BY_ENTITY = "/entity";
        public static final String BY_ACTOR = "/actor/{accountId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Ceremony {
        public static final String BASE = PREFIX + "/ceremonies";
        public static final String BY_ID = "/{ceremonyId}";
        public static final String BY_FAMILY = "/family/{familyId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CeremonyTimeline {
        public static final String BASE = PREFIX + "/ceremony-timelines";
        public static final String BY_ID = "/{timelineId}";
        public static final String BY_CEREMONY = "/ceremony/{ceremonyId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CeremonyTimelinePreparation {
        public static final String BASE = PREFIX + "/ceremony-timeline-preparations";
        public static final String BY_ID = "/{preparationId}";
        public static final String BY_TIMELINE = "/timeline/{timelineId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Dashboard {
        public static final String BASE = PREFIX + "/dashboard";
        public static final String FAMILY = "/family/{familyId}";
        public static final String SYSTEM = "/system";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Family {
        public static final String BASE = PREFIX + "/families";
        public static final String BY_ID = "/{id}";
        public static final String CURRENT_ACCOUNT = "/mine";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Heritage {
        public static final String BASE = PREFIX + "/families/{familyId}";
        public static final String KINSHIP = "/kinship";
        public static final String KINSHIP_PEOPLE = "/kinship/people";
        public static final String FUND = "/fund";
        public static final String FUND_SUMMARY = "/fund/summary";
        public static final String FUND_BY_ID = "/fund/{entryId}";
        public static final String GRAVES = "/graves";
        public static final String GRAVE_MARKERS = "/graves/markers";
        public static final String GRAVE_OPTIONS = "/graves/options";
        public static final String GRAVE_BY_PERSON = "/graves/{personId}";
        public static final String GRAVE_IMAGE = "/graves/{personId}/image";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyAchievement {
        public static final String BASE = PREFIX + "/families/{familyId}/achievements";
        public static final String BY_ID = "/{achievementId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyCategory {
        public static final String BASE = PREFIX + "/family-categories";
        public static final String BY_ID = "/{categoryId}";
        public static final String BY_FAMILY = "/family/{familyId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyEvent {
        public static final String BASE = PREFIX + "/family-events";
        public static final String BY_ID = "/{eventId}";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String FAMILY_EVENT_BY_ID = "/family/{familyId}/{eventId}";
        public static final String SEND_REMINDERS = "/send-reminders";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyInvitation {
        public static final String BASE = PREFIX + "/family-invitations";
        public static final String SENT = "/sent";
        public static final String RECEIVED = "/received";
        public static final String INVITE = "/family/{familyId}";
        public static final String ACCEPT = "/{token}/accept";
        public static final String REJECT = "/{token}/reject";
        public static final String CANCEL = "/{invitationId}/cancel";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyMember {
        public static final String BASE = PREFIX + "/family-members";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String UPDATE_ROLE = "/family/{familyId}/members/{targetAccountId}/role";
        public static final String REMOVE_MEMBER = "/family/{familyId}/members/{targetAccountId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPost {
        public static final String BASE = PREFIX + "/families/{familyId}/posts";
        public static final String BY_ID = "/{postId}";
        public static final String MEDIA = "/media";
        public static final String MEDIA_FILE = "/media/{folder}/{fileName}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPostCategory {
        public static final String BASE = PREFIX + "/family-post-categories";
        public static final String BY_ID = "/{categoryId}";
        public static final String ALL = "/all";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilySubscription {
        public static final String BASE = PREFIX + "/family-subscriptions";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String USAGE_STORAGE = "/family/{familyId}/usage";
        public static final String HISTORY = "/family/{familyId}/history";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class TreeTools {
        public static final String TRASH = "/family-tree/categories/{categoryId}/trash";
        public static final String TRASH_RESTORE = "/family-tree/trash/{trashId}/restore";
        public static final String CHILD_ORDER = "/family-tree/persons/{parentId}/child-order";
        public static final String IMPORT = "/family-tree/categories/{categoryId}/import";
        public static final String QR = "/family-tree/persons/{personId}/qr";
        public static final String SHARES = "/family-tree/categories/{categoryId}/shares";
        public static final String SHARE_BY_ID = "/family-tree/shares/{shareId}";
        public static final String PUBLIC_TREE = "/public-tree/{token}";
        public static final String PHOTOS = "/family-tree/persons/{personId}/photos";
        public static final String PHOTO_BY_ID = "/family-tree/photos/{mediaId}";
        public static final String MEMORIAL = "/family-tree/persons/{personId}/memorial";
        public static final String MEMORIAL_BY_ID = "/family-tree/memorial/{messageId}";
        public static final String PERSON_PROPOSALS = "/family-tree/persons/{personId}/proposals";
        public static final String CATEGORY_PROPOSALS = "/family-tree/categories/{categoryId}/proposals";
        public static final String PROPOSAL_BY_ID = "/family-tree/proposals/{proposalId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyTree {
        public static final String BASE = PREFIX + "/family-tree";
        public static final String CATEGORY_TREE = "/categories/{categoryId}/tree";
        public static final String CATEGORY_PERSONS = "/categories/{categoryId}/persons";
        public static final String PERSON_BY_ID = "/persons/{personId}";
        public static final String PERSON_PARTNERS = "/persons/{personId}/partners";
        public static final String PERSON_MOTHERS = "/persons/{fatherId}/mothers";
        public static final String PERSON_ROOT = "/persons/{personId}/root";
        public static final String PERSON_PARTNER = "/persons/{personId}/partner";
        public static final String PERSON_CHILD = "/persons/{personId}/child";
        public static final String PERSON_CHILDREN = "/persons/{personId}/children";
        public static final String PERSON_RELATIONSHIPS = "/persons/{personId}/relationships";
        public static final String RELATIONSHIP_BY_ID = "/relationships/{relationshipId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Feedback {
        public static final String BASE = PREFIX + "/feedbacks";
        public static final String BY_ID = "/{id}";
        public static final String BY_FEEDBACK_ID = "/{feedbackId}";
        public static final String HANDLE = "/{feedbackId}/handle";
        public static final String ALL = "/all";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Notification {
        public static final String BASE = PREFIX + "/notifications";
        public static final String BY_ID = "/{notificationId}";
        public static final String MARK_READ = "/{notificationId}/read";
        public static final String MARK_READ_ALL = "/read-all";
        public static final String UNREAD_COUNT = "/unread-count";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Payment {
        public static final String BASE = PREFIX + "/payments";
        public static final String BY_ID = "/{paymentId}";
        public static final String BY_FAMILY = "/family/{familyId}";
        public static final String TRANSACTION_BY_ID = "/transactions/{transactionId}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class VNPay {
        public static final String BASE = PREFIX + "/payments/vnpay";
        public static final String CALLBACK = "/callback";
        public static final String IPN = "/ipn";
        public static final String QUOTE = "/quote";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Permission {
        public static final String BASE = PREFIX + "/permissions";
        public static final String LIST = "/list";
        public static final String BY_NAME = "/{permissionName}";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Role {
        public static final String BASE = PREFIX + "/roles";
        public static final String BY_NAME = "/{roleName}";
        public static final String ADD_PERMISSION = "/{roleName}/permissions";
        public static final String REMOVE_PERMISSION = "/{roleName}/permissions";
        public static final String ME = "/me";
        public static final String ME_FAMILY = "/me/family/{familyId}";
        public static final String ME_IS_SYSTEM = "/me/system";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class SubscriptionPlan {
        public static final String BASE = PREFIX + "/subscription-plans";
        public static final String BY_ID = "/{planId}";
        public static final String ACTIVE = "/active";
        public static final String TOGGLE_ACTIVE = "/{planId}/toggle-active";
    }
}
