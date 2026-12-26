package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Notification;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface NotificationRepo extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientAccountIdOrderByCreatedAtDesc(Long recipientAccountId, Pageable pageable);

    Page<Notification> findByRecipientAccountIdAndIsReadOrderByCreatedAtDesc(Long recipientAccountId, Boolean isRead,
                                                                             Pageable pageable);

    long countByRecipientAccountIdAndIsRead(Long recipientAccountId, Boolean isRead);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now " +
           "WHERE n.recipientAccountId = :accountId AND n.isRead = false")
    void markAllAsRead(@Param("accountId") Long accountId, @Param("now") Instant now);

    @Modifying
    @Query("delete from Notification n where n.recipientAccountId = :accountId or n.senderAccountId = :accountId")
    void deleteByAccount(@Param("accountId") Long accountId);

    @Modifying
    @Query("delete from Notification n where n.recipientAccountId = :recipientAccountId")
    void deleteAllByRecipient(@Param("recipientAccountId") Long recipientAccountId);
}
