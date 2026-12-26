package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FamilyEventRes {
    Long familyEventId;
    Long familyId;
    Long createdByAccountId;
    String eventName;
    LocalTime eventTime;
    Integer day;
    Integer month;
    Integer year;
    LocalDate nextOccurrenceDate;
    Integer status;
    Integer calendarType;
    Integer repeatType;
    Integer reminderType;
    String location;
    String locationMapUrl;
    String note;
    Instant createdAt;
    Instant updatedAt;
}
