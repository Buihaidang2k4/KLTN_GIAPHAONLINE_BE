package com.codewithdang.kltn_giaphaonline.constants;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Mã hành động và loại đối tượng lưu trong {@code audit_logs}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuditConstants {

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Action {
        public static final String INVITE_MEMBER = "INVITE_MEMBER";
        public static final String ACCEPT_INVITATION = "ACCEPT_INVITATION";
        public static final String REJECT_INVITATION = "REJECT_INVITATION";
        public static final String CANCEL_INVITATION = "CANCEL_INVITATION";
        public static final String ACCOUNT_CREATE = "ACCOUNT_CREATE";
        public static final String ACCOUNT_UPDATE = "ACCOUNT_UPDATE";
        public static final String ACCOUNT_DELETE = "ACCOUNT_DELETE";
        public static final String AUTH_LOGIN = "AUTH_LOGIN";
        public static final String AUTH_LOGOUT = "AUTH_LOGOUT";
        public static final String ADD_FAMILY_MEMBER = "ADD_FAMILY_MEMBER";
        public static final String UPDATE_FAMILY_MEMBER_ROLE = "UPDATE_FAMILY_MEMBER_ROLE";
        public static final String REMOVE_FAMILY_MEMBER = "REMOVE_FAMILY_MEMBER";
        public static final String FAMILY_CREATE = "FAMILY_CREATE";
        public static final String FAMILY_UPDATE = "FAMILY_UPDATE";
        public static final String FAMILY_DELETE = "FAMILY_DELETE";
        public static final String NODE_CREATE = "NODE_CREATE";
        public static final String NODE_UPDATE = "NODE_UPDATE";
        public static final String NODE_DELETE = "NODE_DELETE";
        public static final String NODE_RELATION_CHANGE = "NODE_RELATION_CHANGE";
        public static final String ALBUM_CREATE = "ALBUM_CREATE";
        public static final String ALBUM_UPDATE = "ALBUM_UPDATE";
        public static final String ALBUM_DELETE = "ALBUM_DELETE";
        public static final String ALBUM_IMAGE_UPLOAD = "ALBUM_IMAGE_UPLOAD";
        public static final String ALBUM_IMAGE_DELETE = "ALBUM_IMAGE_DELETE";
        public static final String EVENT_CREATE = "EVENT_CREATE";
        public static final String EVENT_UPDATE = "EVENT_UPDATE";
        public static final String EVENT_DELETE = "EVENT_DELETE";
        public static final String CEREMONY_CREATE = "CEREMONY_CREATE";
        public static final String CEREMONY_UPDATE = "CEREMONY_UPDATE";
        public static final String CEREMONY_DELETE = "CEREMONY_DELETE";
        public static final String PAYMENT_SUCCESS = "PAYMENT_SUCCESS";
        public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
        public static final String SUBSCRIPTION_CANCEL = "SUBSCRIPTION_CANCEL";

        public static final List<String> ALL = List.of(INVITE_MEMBER, ACCEPT_INVITATION, REJECT_INVITATION, CANCEL_INVITATION, ACCOUNT_CREATE, ACCOUNT_UPDATE, ACCOUNT_DELETE, AUTH_LOGIN, AUTH_LOGOUT, ADD_FAMILY_MEMBER, UPDATE_FAMILY_MEMBER_ROLE, REMOVE_FAMILY_MEMBER, FAMILY_CREATE, FAMILY_UPDATE, FAMILY_DELETE, NODE_CREATE, NODE_UPDATE, NODE_DELETE, NODE_RELATION_CHANGE, ALBUM_CREATE, ALBUM_UPDATE, ALBUM_DELETE, ALBUM_IMAGE_UPLOAD, ALBUM_IMAGE_DELETE, EVENT_CREATE, EVENT_UPDATE, EVENT_DELETE, CEREMONY_CREATE, CEREMONY_UPDATE, CEREMONY_DELETE, PAYMENT_SUCCESS, PAYMENT_FAILED, SUBSCRIPTION_CANCEL);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class EntityType {
        public static final String ACCOUNT = "ACCOUNT";
        public static final String FAMILY = "FAMILY";
        public static final String PERSON = "PERSON";
        public static final String ROLE = "ROLE";
        public static final String PERMISSION = "PERMISSION";
        public static final String PAYMENT = "PAYMENT";
        public static final String SUBSCRIPTION = "SUBSCRIPTION";
        public static final String ARTICLE = "ARTICLE";
        public static final String GENEALOGY_TREE = "GENEALOGY_TREE";

        public static final List<String> ALL = List.of(ACCOUNT, FAMILY, PERSON, ROLE, PERMISSION, PAYMENT, SUBSCRIPTION, ARTICLE, GENEALOGY_TREE);
    }
}
