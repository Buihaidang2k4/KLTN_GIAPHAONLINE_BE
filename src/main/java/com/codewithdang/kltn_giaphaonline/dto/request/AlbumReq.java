package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlbumReq {
    @NotNull(message = "{validation.album.title.required}")
    String title;
    String description;
}
