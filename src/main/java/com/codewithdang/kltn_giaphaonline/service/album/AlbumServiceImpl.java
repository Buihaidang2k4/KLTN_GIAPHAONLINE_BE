package com.codewithdang.kltn_giaphaonline.service.album;

import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import com.codewithdang.kltn_giaphaonline.dto.request.AlbumReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AlbumRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Album;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.AlbumMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AlbumRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AlbumServiceImpl implements AlbumService {
    FamilyDataCleaner familyDataCleaner;

    AlbumRepo albumRepo;
    
    AlbumMapper albumMapper;
    FamilyRepo familyRepo;
    PageMapper pageMapper;
    MinioService minioService;
    AuditLogService auditLogService;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public AlbumRes createAlbum(Long familyId, AlbumReq albumReq) {
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.ALBUM_MANAGE).getAccountId();
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        Album album = albumMapper.toEntity(albumReq);
        album.setFamilyId(familyId);
        album.setCreatedByAccountId(actorId);
        album.setSlug(generateSlug(albumReq.getTitle()));
        albumRepo.save(album);

        writeAuditLog(AuditConstants.Action.ALBUM_CREATE, actorId, familyId, album.getAlbumId(),
                null, Map.of("albumName", String.valueOf(album.getTitle())));
        return toRes(album);
    }

    @Override
    @Transactional
    public AlbumRes updateAlbumById(Long albumId, AlbumReq albumReq) {
        Album album = getAlbum(albumId);
        Long familyId = album.getFamilyId();
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.ALBUM_MANAGE).getAccountId();
        String oldTitle = album.getTitle();
        albumMapper.updateEntityFromRequest(albumReq, album);
        albumRepo.save(album);

        writeAuditLog(AuditConstants.Action.ALBUM_UPDATE, actorId, familyId, albumId,
                Map.of("albumName", String.valueOf(oldTitle)),
                Map.of("albumName", String.valueOf(album.getTitle())));
        return toRes(album);
    }

    /**
     * Xoá album cùng toàn bộ media bên trong. File trên kho lưu trữ chỉ bị xoá sau khi DB đã commit.
     */
    @Override
    @Transactional
    public void deleteAlbumById(Long albumId) {
        Album album = getAlbum(albumId);
        Long familyId = album.getFamilyId();
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.ALBUM_MANAGE).getAccountId();
        String title = album.getTitle();

        familyDataCleaner.deleteAlbums(List.of(album));

        writeAuditLog(AuditConstants.Action.ALBUM_DELETE, actorId, familyId, albumId,
                Map.of("albumName", String.valueOf(title)), null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlbumRes> getAlbumByFamilyId(Long familyId, String keyword, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<Album> albumPage = albumRepo.findAlbumsByFamilyIdAndTitleContainingIgnoreCase(familyId, keyword, pageable);
        return pageMapper.toPageResponse(albumPage, this::toRes);
    }

    @Override
    @Transactional(readOnly = true)
    public AlbumRes getAlbumById(Long albumId) {
        Album album = getAlbum(albumId);
        familyAccessGuard.requireMember(album.getFamilyId());
        return toRes(album);
    }

    // ==================== helpers ====================

    private Album getAlbum(Long albumId) {
        return albumRepo.findById(albumId)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
    }

    private String generateSlug(String title) {
        return title.toLowerCase().replaceAll("\\s+", "-") + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    private AlbumRes toRes(Album album) {
        AlbumRes albumRes = albumMapper.toRes(album);
        if (album.getCoverPath() != null) {
            albumRes.setCoverUrl(minioService.getPresignedUrl(album.getCoverPath()));
        }
        return albumRes;
    }

    private void writeAuditLog(String action, Long actorId, Long familyId, Long albumId,
                               Map<String, Object> oldData, Map<String, Object> newData) {
        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(actorId)
                .auditAction(action)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(newData)
                .entityId(albumId.toString())
                .build());
    }
}
