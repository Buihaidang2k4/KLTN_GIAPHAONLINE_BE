package com.codewithdang.kltn_giaphaonline.service.article;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.request.ArticleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ArticleRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ArticleService {

    ArticleRes createArticle(ArticleReq req, List<RoleDTO> roles);

    ArticleRes updateArticle(Long articleId, ArticleReq req, List<RoleDTO> roles);

    void deleteArticle(Long articleId, List<RoleDTO> roles);

    ArticleRes getById(Long articleId);

    ArticleRes getBySlug(String slug);

    PageResponse<ArticleRes> getAll(String keyword, Integer status, Long categoryId, Pageable pageable);

    // publish / unpublish
    ArticleRes publish(Long articleId, List<RoleDTO> roles);

    ArticleRes unpublish(Long articleId, List<RoleDTO> roles);

    // toggle featured
    ArticleRes toggleFeatured(Long articleId, List<RoleDTO> roles);

    String uploadImage(MultipartFile file, List<RoleDTO> roles);
}
