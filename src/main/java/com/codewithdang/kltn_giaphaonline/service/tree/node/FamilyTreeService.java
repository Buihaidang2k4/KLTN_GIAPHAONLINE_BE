package com.codewithdang.kltn_giaphaonline.service.tree.node;

import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;

import java.util.List;

public interface FamilyTreeService {
    List<FamilyTreeNodeRes> getTree(Long familyCategoryId);

    /** Dựng cây mà không kiểm tra quyền; nơi gọi phải tự kiểm tra (vd link chỉ xem). */
    List<FamilyTreeNodeRes> buildTree(FamilyCategory category);
}
