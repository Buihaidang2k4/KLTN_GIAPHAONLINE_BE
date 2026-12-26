package com.codewithdang.kltn_giaphaonline.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Khoá thông báo thành công trả về cho client. Câu chữ nằm ở {@code i18n/messages*.properties};
 * {@code LocalizedResponseAdvice} dịch theo header Accept-Language.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageKeys {

    private static final String PREFIX = "success.";

    public static boolean isKey(String message) {
        return message != null && message.startsWith(PREFIX);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Auth {
        public static final String LOGIN_SUCCESS = "success.auth.login";
        public static final String REGISTER_SUCCESS = "success.auth.register";
        public static final String REGISTER_BY_INVITATION_SUCCESS = "success.auth.registerByInvitation";
        public static final String REFRESH_TOKEN_SUCCESS = "success.auth.refreshToken";
        public static final String INTROSPECT_SUCCESS = "success.auth.introspect";
        public static final String LOGOUT_SUCCESS = "success.auth.logout";
        public static final String LOGOUT_ALL_SUCCESS = "success.auth.logoutAll";
        public static final String GET_ACTIVE_SESSIONS_SUCCESS = "success.auth.getActiveSessions";
        public static final String VERIFY_ACCOUNT_SUCCESS = "success.auth.verifyAccount";
        public static final String RESEND_TOKEN_VERIFY_ACCOUNT_SUCCESS = "success.auth.resendTokenVerifyAccount";
        public static final String FORGOT_PASSWORD_SEND_OTP_SUCCESS = "success.auth.forgotPasswordSendOtp";
        public static final String FORGOT_PASSWORD_RESEND_OTP_SUCCESS = "success.auth.forgotPasswordResendOtp";
        public static final String VERIFY_FORGOT_PASSWORD_OTP_HASH_SUCCESS = "success.auth.verifyForgotPasswordOtpHash";
        public static final String RESET_PASSWORD_SUCCESS = "success.auth.resetPassword";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Account {
        public static final String GET_ACCOUNTS_SUCCESS = "success.account.getAccounts";
        public static final String GET_ACCOUNT_SUCCESS = "success.account.getAccount";
        public static final String GET_MY_INFO_SUCCESS = "success.account.getMyInfo";
        public static final String CREATE_ACCOUNT_SUCCESS = "success.account.createAccount";
        public static final String CHANGE_PASSWORD_SUCCESS = "success.account.changePassword";
        public static final String UPDATE_ACCOUNT_SUCCESS = "success.account.updateAccount";
        public static final String UPDATE_ACCOUNT_STATUS_SUCCESS = "success.account.updateAccountStatus";
        public static final String UPDATE_AVATAR_SUCCESS = "success.account.updateAvatar";
        public static final String ADD_ROLE_SUCCESS = "success.account.addRole";
        public static final String REMOVE_ROLE_SUCCESS = "success.account.removeRole";
        public static final String SOFT_DELETE_ACCOUNT_SUCCESS = "success.account.softDeleteAccount";
        public static final String HARD_DELETE_ACCOUNT_SUCCESS = "success.account.hardDeleteAccount";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Album {
        public static final String CREATE_ALBUM_SUCCESS = "success.album.createAlbum";
        public static final String UPDATE_ALBUM_SUCCESS = "success.album.updateAlbum";
        public static final String DELETE_ALBUM_SUCCESS = "success.album.deleteAlbum";
        public static final String GET_ALBUMS_BY_FAMILY_SUCCESS = "success.album.getAlbumsByFamily";
        public static final String GET_ALBUM_SUCCESS = "success.album.getAlbum";
        public static final String UPLOAD_MEDIA_SUCCESS = "success.album.uploadMedia";
        public static final String UPLOAD_MULTIPLE_MEDIA_SUCCESS = "success.album.uploadMultipleMedia";
        public static final String GET_ALBUM_MEDIA_SUCCESS = "success.album.getAlbumMedia";
        public static final String UPLOAD_LINK_SUCCESS = "success.album.uploadLink";
        public static final String DELETE_MEDIA_SUCCESS = "success.album.deleteMedia";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ArticleCategory {
        public static final String CREATE_ARTICLE_CATEGORY_SUCCESS = "success.articleCategory.createArticleCategory";
        public static final String UPDATE_ARTICLE_CATEGORY_SUCCESS = "success.articleCategory.updateArticleCategory";
        public static final String DELETE_ARTICLE_CATEGORY_SUCCESS = "success.articleCategory.deleteArticleCategory";
        public static final String GET_ARTICLE_CATEGORY_SUCCESS = "success.articleCategory.getArticleCategory";
        public static final String GET_ALL_ARTICLE_CATEGORY_SUCCESS = "success.articleCategory.getAllArticleCategory";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Article {
        public static final String CREATE_ARTICLE_SUCCESS = "success.article.createArticle";
        public static final String UPDATE_ARTICLE_SUCCESS = "success.article.updateArticle";
        public static final String DELETE_ARTICLE_SUCCESS = "success.article.deleteArticle";
        public static final String GET_ARTICLE_SUCCESS = "success.article.getArticle";
        public static final String GET_ALL_ARTICLES_SUCCESS = "success.article.getAllArticles";
        public static final String PUBLISH_ARTICLE_SUCCESS = "success.article.publishArticle";
        public static final String UNPUBLISH_ARTICLE_SUCCESS = "success.article.unpublishArticle";
        public static final String TOGGLE_FEATURED_SUCCESS = "success.article.toggleFeatured";
        public static final String UPLOAD_IMAGE_SUCCESS = "success.article.uploadImage";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class AuditLog {
        public static final String GET_LOG_BY_FAMILY_SUCCESS = "success.auditLog.getLogByFamily";
        public static final String GET_LOG_BY_ENTITY_SUCCESS = "success.auditLog.getLogByEntity";
        public static final String GET_LOG_BY_ACTOR_SUCCESS = "success.auditLog.getLogByActor";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Ceremony {
        public static final String GET_CEREMONY_SUCCESS = "success.ceremony.getCeremony";
        public static final String GET_CEREMONY_LIST_SUCCESS = "success.ceremony.getCeremonyList";
        public static final String CREATE_CEREMONY_SUCCESS = "success.ceremony.createCeremony";
        public static final String UPDATE_CEREMONY_SUCCESS = "success.ceremony.updateCeremony";
        public static final String DELETE_CEREMONY_SUCCESS = "success.ceremony.deleteCeremony";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CeremonyTimeline {
        public static final String CREATE_TIMELINE_SUCCESS = "success.ceremonyTimeline.createTimeline";
        public static final String GET_TIMELINE_BY_ID_SUCCESS = "success.ceremonyTimeline.getTimelineById";
        public static final String GET_TIMELINE_BY_CEREMONY_SUCCESS = "success.ceremonyTimeline.getTimelineByCeremony";
        public static final String GET_ALL_TIMELINE_SUCCESS = "success.ceremonyTimeline.getAllTimeline";
        public static final String UPDATE_TIMELINE_SUCCESS = "success.ceremonyTimeline.updateTimeline";
        public static final String DELETE_TIMELINE_SUCCESS = "success.ceremonyTimeline.deleteTimeline";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CeremonyTimelinePreparation {
        public static final String CREATE_PREPARATION_SUCCESS = "success.ceremonyTimelinePreparation.createPreparation";
        public static final String GET_PREPARATION_BY_ID_SUCCESS = "success.ceremonyTimelinePreparation.getPreparationById";
        public static final String GET_PREPARATION_BY_TIMELINE_SUCCESS = "success.ceremonyTimelinePreparation.getPreparationByTimeline";
        public static final String GET_ALL_PREPARATION_SUCCESS = "success.ceremonyTimelinePreparation.getAllPreparation";
        public static final String UPDATE_PREPARATION_SUCCESS = "success.ceremonyTimelinePreparation.updatePreparation";
        public static final String DELETE_PREPARATION_SUCCESS = "success.ceremonyTimelinePreparation.deletePreparation";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Dashboard {
        public static final String GET_DASHBOARD_SUCCESS = "success.dashboard.getDashboard";
        public static final String GET_DASHBOARD_SYSTEM_SUCCESS = "success.dashboard.getDashboardSystem";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Family {
        public static final String CREATE_FAMILY_SUCCESS = "success.family.createFamily";
        public static final String GET_FAMILY_SUCCESS = "success.family.getFamily";
        public static final String DELETE_FAMILY_SUCCESS = "success.family.deleteFamily";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Heritage {
        public static final String KINSHIP_SUCCESS = "success.heritage.kinship";
        public static final String FUND_SUCCESS = "success.heritage.fund";
        public static final String FUND_SAVED = "success.heritage.fundSaved";
        public static final String FUND_DELETED = "success.heritage.fundDeleted";
        public static final String GRAVE_SUCCESS = "success.heritage.grave";
        public static final String GRAVE_SAVED = "success.heritage.graveSaved";
        public static final String GRAVE_DELETED = "success.heritage.graveDeleted";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyAchievement {
        public static final String CREATE_ACHIEVEMENT_SUCCESS = "success.familyAchievement.createAchievement";
        public static final String UPDATE_ACHIEVEMENT_SUCCESS = "success.familyAchievement.updateAchievement";
        public static final String DELETE_ACHIEVEMENT_SUCCESS = "success.familyAchievement.deleteAchievement";
        public static final String GET_ACHIEVEMENT_SUCCESS = "success.familyAchievement.getAchievement";
        public static final String GET_ACHIEVEMENTS_SUCCESS = "success.familyAchievement.getAchievements";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyCategory {
        public static final String CREATE_FAMILY_CATEGORY_SUCCESS = "success.familyCategory.createFamilyCategory";
        public static final String UPDATE_FAMILY_CATEGORY_SUCCESS = "success.familyCategory.updateFamilyCategory";
        public static final String DELETE_FAMILY_CATEGORY_SUCCESS = "success.familyCategory.deleteFamilyCategory";
        public static final String GET_FAMILY_CATEGORY_BY_ID_SUCCESS = "success.familyCategory.getFamilyCategoryById";
        public static final String GET_ALL_CATEGORY_BY_FAMILY_ID_SUCCESS = "success.familyCategory.getAllCategoryByFamilyId";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyEvent {
        public static final String CREATE_EVENT_SUCCESS = "success.familyEvent.createEvent";
        public static final String UPDATE_EVENT_SUCCESS = "success.familyEvent.updateEvent";
        public static final String DELETE_EVENT_SUCCESS = "success.familyEvent.deleteEvent";
        public static final String GET_EVENTS_BY_FAMILY_SUCCESS = "success.familyEvent.getEventsByFamily";
        public static final String GET_EVENT_SUCCESS = "success.familyEvent.getEvent";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyInvitation {
        public static final String GET_MY_INVITATION_SENT_SUCCESS = "success.familyInvitation.getMyInvitationSent";
        public static final String GET_MY_INVITATION_RECEIVED_SUCCESS = "success.familyInvitation.getMyInvitationReceived";
        public static final String INVITE_MEMBER_SUCCESS = "success.familyInvitation.inviteMember";
        public static final String ACCEPT_INVITATION_SUCCESS = "success.familyInvitation.acceptInvitation";
        public static final String REJECT_INVITATION_SUCCESS = "success.familyInvitation.rejectInvitation";
        public static final String CANCEL_INVITATION_SUCCESS = "success.familyInvitation.cancelInvitation";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyMember {
        public static final String GET_FAMILY_MEMBER_SUCCESS = "success.familyMember.getFamilyMember";
        public static final String UPDATE_MEMBER_ROLE_SUCCESS = "success.familyMember.updateMemberRole";
        public static final String REMOVE_MEMBER_SUCCESS = "success.familyMember.removeMember";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPost {
        public static final String CREATE_POST_SUCCESS = "success.familyPost.createPost";
        public static final String UPLOAD_MEDIA_SUCCESS = "success.familyPost.uploadMedia";
        public static final String UPDATE_POST_SUCCESS = "success.familyPost.updatePost";
        public static final String DELETE_POST_SUCCESS = "success.familyPost.deletePost";
        public static final String GET_POST_SUCCESS = "success.familyPost.getPost";
        public static final String GET_POSTS_SUCCESS = "success.familyPost.getPosts";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPostCategory {
        public static final String CREATE_POST_CATEGORY_SUCCESS = "success.familyPostCategory.createPostCategory";
        public static final String UPDATE_POST_CATEGORY_SUCCESS = "success.familyPostCategory.updatePostCategory";
        public static final String DELETE_POST_CATEGORY_SUCCESS = "success.familyPostCategory.deletePostCategory";
        public static final String GET_POST_CATEGORY_SUCCESS = "success.familyPostCategory.getPostCategory";
        public static final String GET_POST_CATEGORIES_BY_FAMILY_SUCCESS = "success.familyPostCategory.getPostCategoriesByFamily";
        public static final String GET_ALL_POST_CATEGORIES_SUCCESS = "success.familyPostCategory.getAllPostCategories";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilySubscription {
        public static final String GET_SUBSCRIPTION_HISTORY_SUCCESS = "success.familySubscription.getSubscriptionHistory";
        public static final String GET_FAMILY_SUBSCRIPTION_SUCCESS = "success.familySubscription.getFamilySubscription";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class TreeExtra {
        public static final String SUCCESS = "success.treeExtra.ok";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyTree {
        public static final String GET_FAMILY_TREE_SUCCESS = "success.familyTree.getFamilyTree";
        public static final String CREATE_PERSON_SUCCESS = "success.familyTree.createPerson";
        public static final String UPDATE_PERSON_SUCCESS = "success.familyTree.updatePerson";
        public static final String GET_PERSON_SUCCESS = "success.familyTree.getPerson";
        public static final String DELETE_PERSON_SUCCESS = "success.familyTree.deletePerson";
        public static final String GET_PARTNERS_SUCCESS = "success.familyTree.getPartners";
        public static final String GET_MOTHERS_SUCCESS = "success.familyTree.getMothers";
        public static final String ADD_ROOT_SUCCESS = "success.familyTree.addRoot";
        public static final String ADD_PARTNER_SUCCESS = "success.familyTree.addPartner";
        public static final String ADD_CHILD_SUCCESS = "success.familyTree.addChild";
        public static final String ADD_RELATIONSHIP_SUCCESS = "success.familyTree.addRelationship";
        public static final String REMOVE_RELATIONSHIP_SUCCESS = "success.familyTree.removeRelationship";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Feedback {
        public static final String CREATE_FEEDBACK_SUCCESS = "success.feedback.createFeedback";
        public static final String HANDLE_FEEDBACK_SUCCESS = "success.feedback.handleFeedback";
        public static final String GET_FEEDBACK_SUCCESS = "success.feedback.getFeedback";
        public static final String GET_FEEDBACK_LIST_SUCCESS = "success.feedback.getFeedbackList";
        public static final String DELETE_FEEDBACK_SUCCESS = "success.feedback.deleteFeedback";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Notification {
        public static final String GET_NOTIFICATIONS_SUCCESS = "success.notification.getNotifications";
        public static final String MARK_AS_READ_SUCCESS = "success.notification.markAsRead";
        public static final String MARK_ALL_AS_READ_SUCCESS = "success.notification.markAllAsRead";
        public static final String DELETE_NOTIFICATION_SUCCESS = "success.notification.deleteNotification";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Payment {
        public static final String GET_ALL_PAYMENTS_SUCCESS = "success.payment.getAllPayments";
        public static final String GET_ALL_PAYMENTS_BY_FAMILY_ID_SUCCESS = "success.payment.getAllPaymentsByFamilyId";
        public static final String DELETE_PAYMENT_SUCCESS = "success.payment.deletePayment";
        public static final String GET_PAYMENT_BY_TRANSACTION_ID_SUCCESS = "success.payment.getPaymentByTransactionId";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class VNPay {
        public static final String QUOTE_SUCCESS = "success.vNPay.quote";
        public static final String CREATE_PAYMENT_SUCCESS = "success.vNPay.createPayment";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Permission {
        public static final String GET_ALL_PERMISSIONS_SUCCESS = "success.permission.getAllPermissions";
        public static final String GET_ALL_PERMISSIONS_LIST_SUCCESS = "success.permission.getAllPermissionsList";
        public static final String GET_PERMISSION_SUCCESS = "success.permission.getPermission";
        public static final String CREATE_PERMISSION_SUCCESS = "success.permission.createPermission";
        public static final String UPDATE_PERMISSION_SUCCESS = "success.permission.updatePermission";
        public static final String DELETE_PERMISSION_SUCCESS = "success.permission.deletePermission";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Role {
        public static final String GET_ROLES_SUCCESS = "success.role.getRoles";
        public static final String CREATE_ROLE_SUCCESS = "success.role.createRole";
        public static final String ADD_PERMISSION_TO_ROLE_SUCCESS = "success.role.addPermissionToRole";
        public static final String REMOVE_PERMISSION_FROM_ROLE_SUCCESS = "success.role.removePermissionFromRole";
        public static final String DELETE_ROLE_SUCCESS = "success.role.deleteRole";
        public static final String GET_ROLE_BY_CURRENT_ACCOUNT_SUCCESS = "success.role.getRoleByCurrentAccount";
        public static final String GET_ROLE_BY_FAMILY_SUCCESS = "success.role.getRoleByFamily";
        public static final String CHECK_SYSTEM_ACCOUNT_SUCCESS = "success.role.checkSystemAccount";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class SubscriptionPlan {
        public static final String CREATE_SUBSCRIPTION_PLAN_SUCCESS = "success.subscriptionPlan.createSubscriptionPlan";
        public static final String UPDATE_SUBSCRIPTION_PLAN_SUCCESS = "success.subscriptionPlan.updateSubscriptionPlan";
        public static final String GET_SUBSCRIPTION_PLAN_SUCCESS = "success.subscriptionPlan.getSubscriptionPlan";
        public static final String GET_ALL_SUBSCRIPTION_PLANS_SUCCESS = "success.subscriptionPlan.getAllSubscriptionPlans";
        public static final String GET_ACTIVE_SUBSCRIPTION_PLANS_SUCCESS = "success.subscriptionPlan.getActiveSubscriptionPlans";
        public static final String TOGGLE_SUBSCRIPTION_PLAN_SUCCESS = "success.subscriptionPlan.toggleSubscriptionPlan";
        public static final String DELETE_SUBSCRIPTION_PLAN_SUCCESS = "success.subscriptionPlan.deleteSubscriptionPlan";
    }
}
