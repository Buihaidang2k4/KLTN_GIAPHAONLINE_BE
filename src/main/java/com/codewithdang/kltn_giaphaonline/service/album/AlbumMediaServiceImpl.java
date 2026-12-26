package com.codewithdang.kltn_giaphaonline.service.album;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AlbumMediaRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Album;
import com.codewithdang.kltn_giaphaonline.entity.AlbumMedia;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AlbumMediaRepo;
import com.codewithdang.kltn_giaphaonline.repository.AlbumRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioServiceImpl;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import com.codewithdang.kltn_giaphaonline.utils.UrlUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class AlbumMediaServiceImpl implements AlbumMediaService {

    static int LINK_TIMEOUT_MILLIS = 3000;

    AlbumRepo albumRepo;
    AlbumMediaRepo albumMediaRepo;
    MinioService minioService;
    PageMapper pageMapper;
    AuditLogService auditLogService;
    FamilyAccessGuard familyAccessGuard;
    SubscriptionQuotaGuard quotaGuard;

    /**
     * Tải một file vào album: kiểm tra quyền và dung lượng gói, lưu file, tạo ảnh bìa cho video,
     * cập nhật số lượng/dung lượng album.
     */
    @Override
    @Transactional
    public AlbumMediaRes uploadMedia(Long albumId, MultipartFile file) throws IOException {
        Album album = getAlbum(albumId);
        Long actorId = requireManage(album);
        quotaGuard.requireStorage(album.getFamilyId(), file.getSize());

        Integer mediaType = detectMediaType(file);
        String objectName;
        String thumbnailPath = null;
        switch (mediaType) {
            case TypeConstants.MediaType.IMAGE -> objectName = minioService.uploadImage(file, ConstantUtils.Image);
            case TypeConstants.MediaType.VIDEO -> {
                objectName = minioService.uploadVideo(file, ConstantUtils.Video);
                thumbnailPath = uploadVideoThumbnail(file);
            }
            case TypeConstants.MediaType.DOCUMENT -> objectName = minioService.uploadFile(file, ConstantUtils.Docs);
            default -> objectName = minioService.uploadImage(file, ConstantUtils.Others);
        }

        AlbumMedia albumMedia = albumMediaRepo.save(AlbumMedia.builder()
                .albumId(albumId)
                .title(Optional.ofNullable(file.getOriginalFilename()).orElse("media"))
                .mediaPath(objectName)
                .thumbnailPath(thumbnailPath)
                .mimeType(file.getContentType())
                .fileSizeBytes(file.getSize())
                .mediaType(mediaType)
                .build());

        // set cover nếu chưa có
        if (album.getCoverPath() == null && mediaType == TypeConstants.MediaType.IMAGE) {
            album.setCoverPath(objectName);
        }
        changeAlbumStats(album, 1, file.getSize());

        writeAuditLog(AuditConstants.Action.ALBUM_IMAGE_UPLOAD, actorId, album, albumMedia.getAlbumMediaId(),
                null, buildMediaDataMap(albumMedia, album));
        return toRes(albumMedia);
    }

    /** Thêm một liên kết ngoài vào album (không tải file về). */
    @Override
    @Transactional
    public AlbumMediaRes uploadLink(Long albumId, String url, String title) {
        if (url == null || url.isBlank()) throw new AppException(ErrorCode.INVALID_LINK_URL);
        URI uri = UrlUtils.parseHttpUrl(url)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_URL_FORMAT));

        Album album = getAlbum(albumId);
        requireManage(album);
        Long fileSize = fetchContentLength(uri);

        AlbumMedia albumMedia = albumMediaRepo.save(AlbumMedia.builder()
                .title(title != null && !title.isBlank() ? title : url)
                .albumId(albumId)
                .mediaPath(url)
                .mediaType(TypeConstants.MediaType.LINK)
                .fileSizeBytes(fileSize)
                .build());
        changeAlbumStats(album, 1, fileSize != null ? fileSize : 0L);
        return toRes(albumMedia);
    }

    @Override
    @Transactional
    public List<AlbumMediaRes> uploadMultiple(Long albumId, List<MultipartFile> files) {
        // Kiểm tra tổng dung lượng trước khi tải lên file đầu tiên
        Album album = getAlbum(albumId);
        requireManage(album);
        quotaGuard.requireStorage(album.getFamilyId(),
                files.stream().mapToLong(MultipartFile::getSize).sum());

        return files.stream()
                .map(file -> {
                    try {
                        return uploadMedia(albumId, file);
                    } catch (IOException e) {
                        throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
                    }
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlbumMediaRes> getAlbumMediaByAlbumId(Long albumId, Integer mediaType, Pageable pageable) {
        familyAccessGuard.requireMember(getAlbum(albumId).getFamilyId());
        Page<AlbumMedia> albumMediaPage = albumMediaRepo.searchMedia(albumId, mediaType, pageable);
        return pageMapper.toPageResponse(albumMediaPage, this::toRes);
    }

    @Override
    @Transactional
    public void deleteMedia(Long mediaId) {
        AlbumMedia albumMedia = albumMediaRepo.findById(mediaId)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_MEDIA_NOT_FOUND));
        Album album = getAlbum(albumMedia.getAlbumId());
        Long actorId = requireManage(album);

        if (albumMedia.getMediaPath().equals(album.getCoverPath())) {
            album.setCoverPath(null);
        }
        albumMediaRepo.delete(albumMedia);
        changeAlbumStats(album, -1, -Optional.ofNullable(albumMedia.getFileSizeBytes()).orElse(0L));

        // Liên kết ngoài không có file trong kho; chỉ xoá file sau khi DB đã commit
        TransactionUtils.afterCommit(() -> {
            if (albumMedia.getMediaType() != TypeConstants.MediaType.LINK) {
                minioService.deleteFile(albumMedia.getMediaPath());
            }
            minioService.deleteFile(albumMedia.getThumbnailPath());
        });

        writeAuditLog(AuditConstants.Action.ALBUM_IMAGE_DELETE, actorId, album, mediaId,
                buildMediaDataMap(albumMedia, album), null);
    }

    // ==================== helpers ====================

    private Album getAlbum(Long albumId) {
        return albumRepo.findById(albumId)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
    }

    private Long requireManage(Album album) {
        return familyAccessGuard.require(album.getFamilyId(), PermissionConstants.ALBUM_MANAGE).getAccountId();
    }

    private void changeAlbumStats(Album album, int countDelta, long sizeDelta) {
        int count = Optional.ofNullable(album.getMediaCount()).orElse(0);
        long size = Optional.ofNullable(album.getTotalSize()).orElse(0L);
        album.setMediaCount(Math.max(0, count + countDelta));
        album.setTotalSize(Math.max(0L, size + sizeDelta));
        albumRepo.save(album);
    }

    /** Chỉ hỏi kích thước khi địa chỉ trỏ ra Internet, tránh server bị lợi dụng gọi vào mạng nội bộ. */
    private Long fetchContentLength(URI uri) {
        if (!UrlUtils.isPublicHost(uri)) return null;
        try {
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("HEAD");
            conn.setConnectTimeout(LINK_TIMEOUT_MILLIS);
            conn.setReadTimeout(LINK_TIMEOUT_MILLIS);
            long length = conn.getContentLengthLong();
            conn.disconnect();
            return length > 0 ? length : null;
        } catch (Exception e) {
            log.warn("Cannot fetch content length for url: {}", uri);
            return null;
        }
    }

    private AlbumMediaRes toRes(AlbumMedia media) {
        String mediaUrl = media.getMediaType() == TypeConstants.MediaType.LINK
                ? media.getMediaPath()
                : minioService.getPresignedUrl(media.getMediaPath());
        String thumbnailUrl = media.getThumbnailPath() != null
                ? minioService.getPresignedUrl(media.getThumbnailPath())
                : null;

        return AlbumMediaRes.builder()
                .albumMediaId(media.getAlbumMediaId())
                .albumId(media.getAlbumId())
                .title(media.getTitle())
                .description(media.getDescription())
                .mediaPath(media.getMediaPath())
                .mediaUrl(mediaUrl)
                .thumbnailPath(media.getThumbnailPath())
                .thumbnailUrl(thumbnailUrl)
                .mimeType(media.getMimeType())
                .fileSizeBytes(media.getFileSizeBytes())
                .mediaType(media.getMediaType())
                .build();
    }

    private Integer detectMediaType(MultipartFile file) {
        String type = file.getContentType();
        if (type == null) return TypeConstants.MediaType.OTHER;
        if (type.startsWith("image/")) return TypeConstants.MediaType.IMAGE;
        if (type.startsWith("video/")) return TypeConstants.MediaType.VIDEO;
        if (MinioServiceImpl.DOCUMENT.contains(type)) return TypeConstants.MediaType.DOCUMENT;
        return TypeConstants.MediaType.OTHER;
    }

    /** Ảnh bìa video là phần phụ: không trích được khung hình thì vẫn giữ video, bỏ qua ảnh bìa. */
    private String uploadVideoThumbnail(MultipartFile video) {
        File tempVideo = null;
        File thumbnail = null;
        try {
            tempVideo = File.createTempFile("temp-video-", ".tmp");
            video.transferTo(tempVideo);
            thumbnail = generateThumbnail(tempVideo);
            return minioService.uploadGeneratedImage(thumbnail, ConstantUtils.VideoThumb);
        } catch (Exception e) {
            log.warn("Cannot generate video thumbnail: {}", e.getMessage());
            return null;
        } finally {
            if (tempVideo != null) tempVideo.delete();
            if (thumbnail != null) thumbnail.delete();
        }
    }

    /** Lấy khung hình ở giây thứ 1 (hoặc giữa video nếu ngắn hơn) làm ảnh JPG. */
    private File generateThumbnail(File videoFile) throws IOException {
        File thumbnail = File.createTempFile("thumb-", ".jpg");
        try (FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoFile);
             Java2DFrameConverter converter = new Java2DFrameConverter()) {
            grabber.start();
            long durationMicros = grabber.getLengthInTime();
            grabber.setTimestamp(Math.min(1_000_000L, durationMicros > 0 ? durationMicros / 2 : 0));
            Frame frame = grabber.grabImage();
            if (frame == null) throw new IOException("No frame captured from video");
            ImageIO.write(converter.convert(frame), "jpg", thumbnail);
        }
        return thumbnail;
    }

    private Map<String, Object> buildMediaDataMap(AlbumMedia media, Album album) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", String.valueOf(media.getTitle()));
        data.put("type", TypeConstants.MediaType.nameOf(media.getMediaType()));
        data.put("size", media.getFileSizeBytes() != null ? media.getFileSizeBytes() + " bytes" : null);
        data.put("album", album.getTitle());
        return data;
    }

    private void writeAuditLog(String action, Long actorId, Album album, Long mediaId,
                               Map<String, Object> oldData, Map<String, Object> newData) {
        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(album.getFamilyId())
                .actorAccountId(actorId)
                .auditAction(action)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(newData)
                .entityId(mediaId.toString())
                .build());
    }
}
