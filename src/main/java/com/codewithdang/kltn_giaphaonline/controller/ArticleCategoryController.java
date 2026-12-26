package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateArticleCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateArticleCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.ArticleCategoryRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.articlecategory.ArticleCategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPath.ArticleCategory.BASE)
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Article Management")
public class ArticleCategoryController {
    SecurityUtils securityUtils;
    ArticleCategoryService articleCategoryService;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<ArticleCategoryRes>> create(@RequestBody @Valid CreateArticleCategoryReq req) {
        return ResponseEntity.status(201).body(
                ApiResponse.success(201, MessageKeys.ArticleCategory.CREATE_ARTICLE_CATEGORY_SUCCESS, articleCategoryService.createCategory(req, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.ArticleCategory.BY_ID)
    public ResponseEntity<ApiResponse<ArticleCategoryRes>> update(@PathVariable Long articleCategoryId,
                                                           @RequestBody @Valid UpdateArticleCategoryReq req) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.ArticleCategory.UPDATE_ARTICLE_CATEGORY_SUCCESS, articleCategoryService.updateCategory(articleCategoryId, req, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.ArticleCategory.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long articleCategoryId) {
        articleCategoryService.deleteCategory(articleCategoryId, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.ArticleCategory.DELETE_ARTICLE_CATEGORY_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.ArticleCategory.BY_ID)
    ResponseEntity<ApiResponse<ArticleCategoryRes>> getById(@PathVariable Long articleCategoryId) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.ArticleCategory.GET_ARTICLE_CATEGORY_SUCCESS, articleCategoryService.getCategoryById(articleCategoryId))
        );
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<ArticleCategoryRes>>> getAll(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.ArticleCategory.GET_ALL_ARTICLE_CATEGORY_SUCCESS,
                        articleCategoryService.getAll(keyword, pageable))
        );
    }
}