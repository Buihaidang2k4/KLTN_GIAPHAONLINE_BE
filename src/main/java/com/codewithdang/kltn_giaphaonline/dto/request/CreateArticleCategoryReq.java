package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateArticleCategoryReq {

    @NotBlank(message = "{validation.category.name.required}")
    @Size(min = 2, max = 100, message = "{validation.category.name.length}")
    String name;

    String description;

    @NotNull(message = "{validation.displayOrder.required}")
    @Min(value = 0, message = "{validation.displayOrder.min}")
    Integer displayOrder;
}
