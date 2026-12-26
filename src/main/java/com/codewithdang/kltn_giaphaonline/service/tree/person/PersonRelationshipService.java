package com.codewithdang.kltn_giaphaonline.service.tree.person;

public interface PersonRelationshipService {
    void addRelationship(Long personId, Long partnerId, Integer relationType);
    /** Đổi loại quan hệ của một cặp đã có, ví dụ chuyển sang đã ly hôn. */
    void updateRelationship(Long personId, Long partnerId, Integer relationType);
    void removeRelationship(Long relationshipId);
}
