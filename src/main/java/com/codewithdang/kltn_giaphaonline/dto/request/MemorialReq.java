package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Size;

public record MemorialReq(@Size(max = 500) String message, boolean incense) {
}
