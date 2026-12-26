package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "family_events", indexes = {
        @Index(name = "idx_event_family", columnList = "family_id"),
        @Index(name = "idx_event_person", columnList = "person_id"),
        @Index(name = "idx_event_next_date", columnList = "next_occurrence_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FamilyEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "family_event_id")
    Long familyEventId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "created_by_account_id", nullable = false)
    Long createdByAccountId;

    /** Sự kiện giỗ do hệ thống tạo cho người này; {@code null} là sự kiện tạo tay. */
    @Column(name = "person_id")
    Long personId;

    @Column(name = "event_name")
    String eventName;

    @Column(name = "event_time")
    @JsonFormat(pattern = "HH:mm:ss")
    LocalTime eventTime;

    @Column(name = "event_day")
    Integer day;

    @Column(name = "event_month")
    Integer month;

    // có thể null nếu là event lặp hàng năm
    @Column(name = "event_year", nullable = true)
    Integer year;

    // Next occurrence in solar calendar (computed)
    @Column(name = "next_occurrence_date")
    LocalDate nextOccurrenceDate;

    @Column(name = "calendar_type", length = 20)
    Integer calendarType;

    @Column(name = "repeat_type", length = 20)
    Integer repeatType;

    @Column(name = "reminder_type", length = 20)
    Integer reminderType;

    // Lưu địa danh hành chính hoặc tên gợi nhớ.
    @Column(name = "location", length = 500)
    String location;

    // Lưu dữ liệu để hiển thị bản đồ.
    @Column(name = "location_map_url", columnDefinition = "TEXT")
    String locationMapUrl;

    @Column(name = "note", length = 500)
    String note;

    @Column(name = "status", length = 20)
    Integer status;

    @CreationTimestamp
    @Column(name = "created_at")
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;

    @Override
    protected Boolean lifecycleActive() {
        return status != StatusConstants.FamilyEvent.INACTIVE;
    }
}
