package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArticleReq {
    @NotBlank(message = "{validation.title.required}")
    String title;

    String summary;
    String content;
    Boolean isFeatured;
    String metaTitle;
    String metaDescription;

    @NotNull(message = "{validation.article.contentFormat.required}")
    @Min(1) @Max(2)
    Integer contentFormat;

    Long articleCategoryId;
    MultipartFile thumbnail;
}
