package com.codewithdang.kltn_giaphaonline.service.post;

import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import org.springframework.web.util.UriUtils;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyPostReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyPostRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.entity.FamilyPost;
import com.codewithdang.kltn_giaphaonline.entity.FamilyPostCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyPostCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyPostRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import com.codewithdang.kltn_giaphaonline.utils.HtmlUtils;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyPostServiceImpl implements FamilyPostService {

    static int EXCERPT_LENGTH = 200;

    FamilyPostRepo familyPostRepo;
    FamilyPostCategoryRepo postCategoryRepo;
    AccountRepo accountRepo;
    MinioService minioService;
    PageMapper pageMapper;
    FamilyAccessGuard familyAccessGuard;
    SubscriptionQuotaGuard quotaGuard;

    /** Làm sạch HTML trước khi lưu; bài không chọn trạng thái được giữ ở bản nháp. */
    @Override
    @Transactional
    public FamilyPostRes create(Long familyId, FamilyPostReq req, MultipartFile thumbnail) {
        FamilyMember member = familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);

        FamilyPost post = FamilyPost.builder()
                .familyId(familyId)
                .categoryId(checkedCategoryId(familyId, req.getCategoryId()))
                .title(req.getTitle().trim())
                .content(HtmlUtils.sanitize(req.getContent()))
                .postType(req.getPostType() != null ? req.getPostType() : TypeConstants.FamilyPostType.OTHERS)
                .createdByAccountId(member.getAccountId())
                .build();
        applyStatus(post, req.getStatus() != null ? req.getStatus() : StatusConstants.FamilyPost.DRAFT);
        if (hasFile(thumbnail)) {
            post.setThumbnailPath(minioService.uploadImage(thumbnail, ConstantUtils.Image));
        }

        return toDetail(familyPostRepo.save(post));
    }

    /** Ảnh đại diện cũ chỉ bị xoá khỏi kho sau khi giao dịch thành công. */
    @Override
    @Transactional
    public FamilyPostRes update(Long familyId, Long postId, FamilyPostReq req, MultipartFile thumbnail) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        FamilyPost post = getPostOrThrow(familyId, postId);

        post.setTitle(req.getTitle().trim());
        post.setContent(HtmlUtils.sanitize(req.getContent()));
        post.setCategoryId(checkedCategoryId(familyId, req.getCategoryId()));
        if (req.getPostType() != null) post.setPostType(req.getPostType());
        if (req.getStatus() != null) applyStatus(post, req.getStatus());

        if (hasFile(thumbnail)) {
            deleteThumbnailAfterCommit(post.getThumbnailPath());
            post.setThumbnailPath(minioService.uploadImage(thumbnail, ConstantUtils.Image));
        } else if (req.isRemoveThumbnail()) {
            deleteThumbnailAfterCommit(post.getThumbnailPath());
            post.setThumbnailPath(null);
        }

        // flush để updatedAt trong kết quả trả về là thời điểm vừa sửa
        return toDetail(familyPostRepo.saveAndFlush(post));
    }

    /** Xoá mềm: bài biến mất khỏi mọi danh sách nhưng dữ liệu và ảnh vẫn còn để khôi phục khi cần. */
    @Override
    @Transactional
    public void delete(Long familyId, Long postId) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        FamilyPost post = getPostOrThrow(familyId, postId);
        post.setDeletedAt(Instant.now());
        familyPostRepo.save(post);
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyPostRes getById(Long familyId, Long postId) {
        FamilyMember member = familyAccessGuard.require(familyId, PermissionConstants.POST_VIEW_PUBLIC);
        FamilyPost post = getPostOrThrow(familyId, postId);
        boolean readable = post.getStatus() == StatusConstants.FamilyPost.PUBLISHED
                || post.getCreatedByAccountId().equals(member.getAccountId())
                || familyAccessGuard.hasPermission(member, PermissionConstants.POST_MANAGE);
        if (!readable) throw new AppException(ErrorCode.FAMILY_POST_NOT_EXISTED);
        return toDetail(post);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyPostRes> getByFamily(Long familyId, Long categoryId, Integer status, String keyword,
                                                  Pageable pageable) {
        FamilyMember member = familyAccessGuard.require(familyId, PermissionConstants.POST_VIEW_PUBLIC);
        Page<FamilyPost> page = familyPostRepo.search(familyId, categoryId, status,
                keyword == null ? "" : keyword.trim(),
                familyAccessGuard.hasPermission(member, PermissionConstants.POST_MANAGE),
                member.getAccountId(),
                pageable);
        return pageMapper.toPageResponse(page, toResList(page.getContent(), false));
    }

    @Override
    public String uploadMedia(Long familyId, MultipartFile file) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        if (!hasFile(file)) throw new AppException(ErrorCode.INVALID_FILE_TYPE);
        quotaGuard.requireStorage(familyId, file.getSize());
        boolean video = file.getContentType() != null && file.getContentType().startsWith("video/");
        String folder = mediaFolder(familyId);
        String path = video ? minioService.uploadVideo(file, folder) : minioService.uploadImage(file, folder);
        // path = posts/{familyId}/{uuid}/{tên file}; đổi sang địa chỉ API để không bị hết hạn
        String[] parts = path.substring(folder.length() + 1).split("/", 2);
        return "/api/families/" + familyId + "/posts/media/" + parts[0] + "/"
                + UriUtils.encodePathSegment(parts[1], StandardCharsets.UTF_8);
    }

    @Override
    public String mediaUrl(Long familyId, UUID folder, String fileName) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_VIEW_PUBLIC);
        return minioService.getPresignedUrl(mediaFolder(familyId) + "/" + folder + "/" + fileName);
    }

    // ==================== helpers ====================

    private static String mediaFolder(Long familyId) {
        return "posts/" + familyId;
    }

    private FamilyPost getPostOrThrow(Long familyId, Long postId) {
        return familyPostRepo.findById(postId)
                .filter(post -> post.getDeletedAt() == null && familyId.equals(post.getFamilyId()))
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_POST_NOT_EXISTED));
    }

    /** Danh mục phải thuộc đúng dòng họ của bài viết. */
    private Long checkedCategoryId(Long familyId, Long categoryId) {
        if (categoryId == null) return null;
        return postCategoryRepo.findByFamilyIdAndCategoryId(familyId, categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_POST_CATEGORY_NOT_EXISTED))
                .getCategoryId();
    }

    /** Ngày đăng được ghi ở lần xuất bản đầu tiên và mất khi bài trở lại bản nháp. */
    private void applyStatus(FamilyPost post, Integer status) {
        post.setStatus(status);
        if (status == StatusConstants.FamilyPost.DRAFT) {
            post.setPublishedAt(null);
        } else if (status == StatusConstants.FamilyPost.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(Instant.now());
        }
    }

    private boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private void deleteThumbnailAfterCommit(String path) {
        if (path != null) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(path));
        }
    }

    private FamilyPostRes toDetail(FamilyPost post) {
        return toResList(List.of(post), true).getFirst();
    }

    /** Nạp tên danh mục và tên người đăng cho cả danh sách bằng hai truy vấn. */
    private List<FamilyPostRes> toResList(List<FamilyPost> posts, boolean withContent) {
        Map<Long, FamilyPostCategory> categories = Lookups.byId(postCategoryRepo, posts,
                FamilyPost::getCategoryId, FamilyPostCategory::getCategoryId);
        Map<Long, Account> authors =
                Lookups.byId(accountRepo, posts, FamilyPost::getCreatedByAccountId, Account::getAccountId);
        return posts.stream()
                .map(post -> toRes(post,
                        categories.get(post.getCategoryId()),
                        authors.get(post.getCreatedByAccountId()),
                        withContent))
                .toList();
    }

    private FamilyPostRes toRes(FamilyPost post, FamilyPostCategory category, Account author, boolean withContent) {
        return FamilyPostRes.builder()
                .familyPostId(post.getFamilyPostId())
                .familyId(post.getFamilyId())
                .categoryId(post.getCategoryId())
                .categoryName(category != null ? category.getName() : null)
                .title(post.getTitle())
                .excerpt(excerptOf(post.getContent()))
                .content(withContent ? post.getContent() : null)
                .thumbnailUrl(post.getThumbnailPath() != null
                        ? minioService.getPresignedUrl(post.getThumbnailPath()) : null)
                .postType(post.getPostType())
                .status(post.getStatus())
                .publishedAt(post.getPublishedAt())
                .createdByAccountId(post.getCreatedByAccountId())
                .createdByAccountName(author != null ? author.getFullName() : null)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    private String excerptOf(String content) {
        String text = HtmlUtils.toPlainText(content);
        return text.length() <= EXCERPT_LENGTH ? text : text.substring(0, EXCERPT_LENGTH).stripTrailing() + "…";
    }
}
