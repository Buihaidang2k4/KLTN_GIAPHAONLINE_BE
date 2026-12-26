package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.AlbumReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AlbumMediaRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AlbumRes;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.album.AlbumMediaService;
import com.codewithdang.kltn_giaphaonline.service.album.AlbumService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(ApiPath.Album.BASE)
@RequiredArgsConstructor
@Tag(name = "Album Management")
public class AlbumController {

    private final AlbumService albumService;
    private final AlbumMediaService albumMediaService;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<AlbumRes>> createAlbum(
            @RequestParam Long familyId,
            @Valid @RequestBody AlbumReq request) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.Album.CREATE_ALBUM_SUCCESS,
                albumService.createAlbum(familyId, request)));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Album.BY_ID)
    public ResponseEntity<ApiResponse<AlbumRes>> updateAlbum(
            @PathVariable Long albumId,
            @Valid @RequestBody AlbumReq request) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.UPDATE_ALBUM_SUCCESS,
                albumService.updateAlbumById(albumId, request)));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Album.BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteAlbum(@PathVariable Long albumId) {
        albumService.deleteAlbumById(albumId);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.DELETE_ALBUM_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Album.BY_FAMILY)
    public ResponseEntity<ApiResponse<PageResponse<AlbumRes>>> getAlbumsByFamily(
            @PathVariable Long familyId,
            @RequestParam(required = false, defaultValue = "") java.lang.String keyword,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.GET_ALBUMS_BY_FAMILY_SUCCESS,
                albumService.getAlbumByFamilyId(familyId, keyword, pageable)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Album.BY_ID)
    public ResponseEntity<ApiResponse<AlbumRes>> getAlbumById(@PathVariable Long albumId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.GET_ALBUM_SUCCESS,
                albumService.getAlbumById(albumId)));
    }

    @OperatorAction(OperatorConstants.IMPORT)
    @PostMapping(ApiPath.Album.MEDIA)
    public ResponseEntity<ApiResponse<AlbumMediaRes>> uploadMedia(
            @PathVariable Long albumId,
            @RequestParam MultipartFile file) throws IOException {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.Album.UPLOAD_MEDIA_SUCCESS,
                albumMediaService.uploadMedia(albumId, file)));
    }

    @OperatorAction(OperatorConstants.IMPORT)
    @PostMapping(ApiPath.Album.MEDIA_MULTIPLE)
    public ResponseEntity<ApiResponse<List<AlbumMediaRes>>> uploadMultiple(
            @PathVariable Long albumId,
            @RequestParam List<MultipartFile> files) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.Album.UPLOAD_MULTIPLE_MEDIA_SUCCESS,
                albumMediaService.uploadMultiple(albumId, files)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Album.MEDIA)
    public ResponseEntity<ApiResponse<PageResponse<AlbumMediaRes>>> getMediaByAlbum(
            @PathVariable Long albumId,
            @RequestParam(required = false, defaultValue = "") Integer mediaType,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.GET_ALBUM_MEDIA_SUCCESS,
                albumMediaService.getAlbumMediaByAlbumId(albumId, mediaType, pageable)));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.Album.MEDIA_LINK)
    public ResponseEntity<ApiResponse<AlbumMediaRes>> uploadLink(
            @PathVariable Long albumId,
            @RequestParam String url,
            @RequestParam(required = false) String title) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.Album.UPLOAD_LINK_SUCCESS,
                albumMediaService.uploadLink(albumId, url, title)));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Album.MEDIA_DELETE)
    public ResponseEntity<ApiResponse<Void>> deleteMedia(@PathVariable Long mediaId) {
        albumMediaService.deleteMedia(mediaId);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.Album.DELETE_MEDIA_SUCCESS, null));
    }
}
