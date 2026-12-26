package com.codewithdang.kltn_giaphaonline.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilyEventReq {
    @NotNull(message = "{validation.event.name.required}")
    String eventName;
    @JsonFormat(pattern = "HH:mm:ss")
    LocalTime eventTime;
    @NotNull(message = "{validation.event.day.required}")
    @Min(1)
    @Max(31)
    Integer day;
    Integer month;
    Integer year;
    @Min(1) @Max(2)
    Integer status;
    @Min(1) @Max(2)
    Integer calendarType;
    @Min(1) @Max(3)
    Integer repeatType;
    @Min(1) @Max(5)
    Integer reminderType;
    String location;
    String locationMapUrl;
    String note;
}
