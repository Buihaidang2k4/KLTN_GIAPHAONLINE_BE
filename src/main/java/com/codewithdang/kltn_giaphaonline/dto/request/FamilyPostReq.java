package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Dữ liệu tạo/sửa bài viết. Khi sửa, {@code title}, {@code content} và {@code categoryId} được ghi đè toàn bộ
 * ({@code categoryId = null} nghĩa là bỏ danh mục); {@code status} và {@code postType} để trống thì giữ nguyên.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilyPostReq {

    @NotBlank(message = "{validation.title.required}")
    @Size(max = 255, message = "{validation.title.tooLong}")
    String title;

    String content;

    Long categoryId;

    @Min(1) @Max(5)
    Integer postType;

    @Min(1) @Max(4)
    Integer status;

    /** Chỉ dùng khi sửa: bỏ ảnh đại diện đang có mà không tải ảnh mới. */
    boolean removeThumbnail;
}
