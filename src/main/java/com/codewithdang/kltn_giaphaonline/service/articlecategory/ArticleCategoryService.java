package com.codewithdang.kltn_giaphaonline.service.articlecategory;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;

import com.codewithdang.kltn_giaphaonline.dto.request.CreateArticleCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateArticleCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ArticleCategoryRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ArticleCategoryService {
    ArticleCategoryRes createCategory(CreateArticleCategoryReq req, List<RoleDTO> roles);

    ArticleCategoryRes updateCategory(Long articleCategoryId, UpdateArticleCategoryReq req, List<RoleDTO> roles);

    void deleteCategory(Long articleCategoryId, List<RoleDTO> roles);

    ArticleCategoryRes getCategoryById(Long articleCategoryId);

    PageResponse<ArticleCategoryRes> getAll(String keyword, Pageable pageable);
}
