package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.EmailOutbox;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Các câu update có điều kiện để nhiều luồng/instance không ghi đè trạng thái của nhau. */
@Repository
public interface EmailOutboxRepo extends JpaRepository<EmailOutbox, Long> {

    String PENDING = "1";
    String PUBLISHED = "2";
    String SENT = "3";
    String DEAD = "4";
    String EXPIRED = "5";

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from EmailOutbox o where o.id = :id")
    Optional<EmailOutbox> findByIdForUpdate(@Param("id") Long id);

    @Query("select o.id from EmailOutbox o where o.status = " + PENDING
            + " and o.nextAttemptAt <= :now order by o.nextAttemptAt")
    List<Long> findDueIds(@Param("now") Instant now, Pageable pageable);

    /** Giành quyền đẩy một phiếu: chỉ một nơi nhận được 1, các nơi khác nhận 0. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.nextAttemptAt = :leaseUntil where o.id = :id and o.status = " + PENDING
            + " and o.nextAttemptAt <= :now")
    int claim(@Param("id") Long id, @Param("now") Instant now, @Param("leaseUntil") Instant leaseUntil);

    /** So cả số đợt lỗi: nếu consumer đã báo lỗi trong lúc chờ xác nhận thì không ghi đè lịch thử lại. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.status = " + PUBLISHED + ", o.publishedAt = :now "
            + "where o.id = :id and o.status = " + PENDING + " and o.attempts = :attempts")
    int markPublished(@Param("id") Long id, @Param("attempts") int attempts, @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.nextAttemptAt = :retryAt, o.lastError = :error "
            + "where o.id = :id and o.status = " + PENDING)
    int markPublishFailed(@Param("id") Long id, @Param("retryAt") Instant retryAt, @Param("error") String error);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.status = " + SENT + ", o.sentAt = :now, o.payload = null, o.lastError = null, "
            + "o.isActive = 0 "
            + "where o.id = :id and o.status <> " + SENT)
    int markSent(@Param("id") Long id, @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.lastError = :error where o.id = :id")
    int recordError(@Param("id") Long id, @Param("error") String error);

    /** Phiếu PUBLISHED quá lâu mà không có kết quả (vd hàng đợi bị xoá) thì đẩy lại. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.status = " + PENDING + ", o.nextAttemptAt = :now "
            + "where o.status = " + PUBLISHED + " and o.publishedAt < :publishedBefore")
    int requeueStale(@Param("publishedBefore") Instant publishedBefore, @Param("now") Instant now);

    @Query("select o from EmailOutbox o where o.alertedAt is null and (o.status = " + DEAD
            + " or (o.status = " + EXPIRED + " and o.lastError is not null)) order by o.id")
    List<EmailOutbox> findUnalertedFailures(Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EmailOutbox o set o.alertedAt = :now where o.id in :ids")
    int markAlerted(@Param("ids") Collection<Long> ids, @Param("now") Instant now);
}
