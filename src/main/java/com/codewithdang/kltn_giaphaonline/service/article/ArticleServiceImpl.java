package com.codewithdang.kltn_giaphaonline.service.article;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.HtmlUtils;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import org.springframework.data.domain.Page;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.List;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.ArticleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ArticleRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Article;
import com.codewithdang.kltn_giaphaonline.entity.ArticleCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.ArticleCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.ArticleRepo;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.utils.SlugUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArticleServiceImpl implements ArticleService {
    AccountRepo accountRepo;

    ArticleRepo articleRepo;
    ArticleCategoryRepo articleCategoryRepo;
    MinioService minioService;
    PageMapper pageMapper;
    SecurityUtils securityUtils;

    /** Tạo bài viết ở trạng thái nháp: sinh slug không trùng, làm sạch HTML và tải ảnh bìa lên MinIO. */
    @Override
    @Transactional
    public ArticleRes createArticle(ArticleReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        String slug = SlugUtil.toSlug(req.getTitle());
        if (articleRepo.existsBySlug(slug))
            slug = slug + "-" + System.currentTimeMillis();

        ArticleCategory category = null;
        if (req.getArticleCategoryId() != null) {
            category = getCategory(req.getArticleCategoryId());
        }

        String thumbnailUrl = null;
        if (req.getThumbnail() != null && !req.getThumbnail().isEmpty()) {
            thumbnailUrl = minioService.uploadImage(req.getThumbnail(), ConstantUtils.Image);
        }

        Article article = Article.builder()
                .title(req.getTitle())
                .slug(slug)
                .summary(req.getSummary())
                .content(HtmlUtils.sanitize(req.getContent()))
                .thumbnailUrl(thumbnailUrl)
                .contentFormat(req.getContentFormat())
                .isFeatured(req.getIsFeatured() != null ? req.getIsFeatured() : false)
                .metaTitle(req.getMetaTitle())
                .metaDescription(req.getMetaDescription())
                .status(StatusConstants.Article.DRAFT)
                .articleCategoryId(category != null ? category.getArticleCategoryId() : null)
                .createdByAccountId(securityUtils.getCurrentAccount().getAccountId())
                .build();

        return toRes(articleRepo.save(article));
    }

    /** Chỉ cập nhật các trường được gửi lên. Ảnh bìa cũ bị xoá sau khi giao dịch thành công. */
    @Override
    @Transactional
    public ArticleRes updateArticle(Long articleId, ArticleReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        Article article = getArticleOrThrow(articleId);

        if (req.getTitle() != null && !req.getTitle().equals(article.getTitle())) {
            String newSlug = SlugUtil.toSlug(req.getTitle());
            if (articleRepo.existsBySlug(newSlug) && !newSlug.equals(article.getSlug()))
                newSlug = newSlug + "-" + System.currentTimeMillis();
            article.setSlug(newSlug);
            article.setTitle(req.getTitle());
        }

        if (req.getThumbnail() != null && !req.getThumbnail().isEmpty()) {
            String oldThumbnail = article.getThumbnailUrl();
            article.setThumbnailUrl(minioService.uploadImage(req.getThumbnail(), ConstantUtils.Image));
            if (oldThumbnail != null) {
                TransactionUtils.afterCommit(() -> minioService.deleteFile(oldThumbnail));
            }
        }

        if (req.getArticleCategoryId() != null) {
            article.setArticleCategoryId(getCategory(req.getArticleCategoryId()).getArticleCategoryId());
        }

        if (req.getSummary() != null) article.setSummary(req.getSummary());
        if (req.getContent() != null) article.setContent(HtmlUtils.sanitize(req.getContent()));
        if (req.getContentFormat() != null) article.setContentFormat(req.getContentFormat());
        if (req.getIsFeatured() != null) article.setIsFeatured(req.getIsFeatured());
        if (req.getMetaTitle() != null) article.setMetaTitle(req.getMetaTitle());
        if (req.getMetaDescription() != null) article.setMetaDescription(req.getMetaDescription());

        return toRes(articleRepo.save(article));
    }

    /** Xoá mềm: bài viết biến mất khỏi mọi danh sách nhưng dữ liệu vẫn còn để khôi phục khi cần. */
    @Override
    @Transactional
    public void deleteArticle(Long articleId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        Article article = getArticleOrThrow(articleId);
        article.setDeletedAt(Instant.now());
        article.setArticleCategoryId(null);
        articleRepo.save(article);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleRes getById(Long articleId) {
        Article article = getArticleOrThrow(articleId);
        requireReadable(article);
        return toRes(article);
    }

    /** Đọc bài theo slug; chỉ lượt đọc của độc giả mới được tính vào lượt xem. */
    @Override
    @Transactional
    public ArticleRes getBySlug(String slug) {
        Long articleId = articleRepo.findBySlug(slug)
                .filter(a -> a.getDeletedAt() == null)
                .orElseThrow(() -> new AppException(ErrorCode.ARTICLE_NOT_EXISTED))
                .getArticleId();
        if (!isContentManager()) {
            requireReadable(getArticleOrThrow(articleId));
            articleRepo.increaseViewCount(articleId);
        }
        return toRes(getArticleOrThrow(articleId));
    }

    /** Người ngoài chỉ thấy bài đã xuất bản, người quản trị nội dung thấy mọi trạng thái. */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArticleRes> getAll(String keyword, Integer status, Long categoryId, Pageable pageable) {
        Integer visibleStatus = isContentManager() ? status : StatusConstants.Article.PUBLISHED;
        Page<Article> page = articleRepo.search(keyword, visibleStatus, categoryId, pageable);
        return pageMapper.toPageResponse(page, toResList(page.getContent()));
    }

    @Override
    @Transactional
    public ArticleRes publish(Long articleId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        Article article = getArticleOrThrow(articleId);
        article.setStatus(StatusConstants.Article.PUBLISHED);
        article.setPublishedAt(Instant.now());
        return toRes(articleRepo.save(article));
    }

    @Override
    @Transactional
    public ArticleRes unpublish(Long articleId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        Article article = getArticleOrThrow(articleId);
        article.setStatus(StatusConstants.Article.DRAFT);
        article.setPublishedAt(null);
        return toRes(articleRepo.save(article));
    }

    @Override
    @Transactional
    public ArticleRes toggleFeatured(Long articleId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        Article article = getArticleOrThrow(articleId);
        article.setIsFeatured(!Boolean.TRUE.equals(article.getIsFeatured()));
        return toRes(articleRepo.save(article));
    }

    @Override
    public String uploadImage(MultipartFile file, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_CONTENT_MANAGE), true);

        if (file == null || file.isEmpty())
            throw new AppException(ErrorCode.INVALID_FILE_TYPE);
        String path = minioService.uploadImage(file, ConstantUtils.Image);
        return minioService.getPresignedUrl(path);
    }

    // ==================== helpers ====================

    private boolean isContentManager() {
        return !ValidateUtils.checkUserRoleUnauthorized(securityUtils.getCurrentRoles(), List.of(PermissionConstants.SYS_CONTENT_MANAGE), false);
    }

    private void requireReadable(Article article) {
        if (article.getStatus() != StatusConstants.Article.PUBLISHED && !isContentManager()) {
            throw new AppException(ErrorCode.ARTICLE_NOT_EXISTED);
        }
    }

    private ArticleCategory getCategory(Long categoryId) {
        return articleCategoryRepo.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.ARTICLE_CATEGORY_NOT_EXISTED));
    }

    private Article getArticleOrThrow(Long articleId) {
        return articleRepo.findById(articleId)
                .filter(a -> a.getDeletedAt() == null)
                .orElseThrow(() -> new AppException(ErrorCode.ARTICLE_NOT_EXISTED));
    }

    private ArticleRes toRes(Article article) {
        return toResList(List.of(article)).getFirst();
    }

    /** Nạp tên danh mục và tên tác giả cho cả danh sách bằng hai truy vấn. */
    private List<ArticleRes> toResList(List<Article> articles) {
        Map<Long, ArticleCategory> categories = Lookups.byId(articleCategoryRepo, articles,
                Article::getArticleCategoryId, ArticleCategory::getArticleCategoryId);
        Map<Long, Account> authors =
                Lookups.byId(accountRepo, articles, Article::getCreatedByAccountId, Account::getAccountId);
        return articles.stream()
                .map(article -> toRes(article,
                        categories.get(article.getArticleCategoryId()),
                        authors.get(article.getCreatedByAccountId())))
                .toList();
    }

    private ArticleRes toRes(Article a, ArticleCategory category, Account author) {
        String thumbnailUrl = a.getThumbnailUrl() != null ? minioService.getPresignedUrl(a.getThumbnailUrl()) : null;

        return ArticleRes.builder()
                .articleId(a.getArticleId())
                .slug(a.getSlug())
                .title(a.getTitle())
                .summary(a.getSummary())
                .thumbnailUrl(thumbnailUrl)
                .content(a.getContent())
                .viewCount(a.getViewCount())
                .isFeatured(a.getIsFeatured())
                .metaTitle(a.getMetaTitle())
                .metaDescription(a.getMetaDescription())
                .contentFormat(a.getContentFormat())
                .status(a.getStatus())
                .publishedAt(a.getPublishedAt())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .articleCategoryId(a.getArticleCategoryId())
                .articleCategoryName(category != null ? category.getName() : null)
                .createdByAccountId(a.getCreatedByAccountId())
                .createdByAccountName(author != null ? author.getFullName() : null)
                .build();
    }
}
