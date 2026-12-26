package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdatePersonReq {
    String fullName;
    @Min(1) @Max(3)
    Integer gender;
    String phoneNumber;
    LocalDate birthDate;
    LocalDate deathDate;
    String originPlace;
    String placeOfResidence;
    String graveLocation;
    @Min(1) @Max(3)
    Integer lifeStatus;
    String biography;
    String slug;
    MultipartFile avatar; // file ảnh đại diện, null nếu không cập nhật
}
