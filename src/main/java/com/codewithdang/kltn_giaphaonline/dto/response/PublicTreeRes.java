package com.codewithdang.kltn_giaphaonline.dto.response;

import java.util.List;

public record PublicTreeRes(String familyName, List<FamilyTreeNodeRes> people) {
}
