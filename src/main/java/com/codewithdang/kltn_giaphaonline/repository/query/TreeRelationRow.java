package com.codewithdang.kltn_giaphaonline.repository.query;

import lombok.Data;

/** Một cặp vợ chồng/bạn đời. */
@Data
public class TreeRelationRow {
    private Long personId;
    private Long partnerId;
    private Integer relationType;
}
