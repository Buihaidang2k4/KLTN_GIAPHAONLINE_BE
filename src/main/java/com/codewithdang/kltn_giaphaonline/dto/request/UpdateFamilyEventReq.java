package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateFamilyEventReq {
    String eventName;
    LocalTime eventTime;
    Integer day;
    Integer month;
    Integer year;
    @Min(1) @Max(2)
    Integer calendarType;
    @Min(1) @Max(3)
    Integer repeatType;
    @Min(1) @Max(5)
    Integer reminderType;
    Integer status;
    String locationMapUrl;
    String location;
    String note;
}
