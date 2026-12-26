package com.codewithdang.kltn_giaphaonline.service.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import io.minio.*;
import io.minio.http.Method;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MinioServiceImpl implements MinioService {

    MinioClient minioClient;

    @NonFinal
    @Value("${minio.bucket}")
    String bucketName;

    @NonFinal
    @Value("${minio.presign-expire}")
    int expire;

    public static final List<String> IMAGE = List.of(
            "image/jpeg",
            "image/png",
            "image/jpg",
            "image/webp",
            "image/gif",
            "image/bmp",
            "image/svg+xml",
            "image/tiff",
            "image/x-icon",
            "image/heic",
            "image/heif",
            "image/avif"
    );

    public static final List<String> VIDEO = List.of(
            "video/mp4", "video/x-matroska", "video/x-msvideo"
    );

    public static final List<String> DOCUMENT = List.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain",
            "application/rtf",
            "application/vnd.oasis.opendocument.text",
            "application/vnd.apple.pages",
            "application/x-abiword",
            "application/vnd.wordperfect",
            "text/markdown",
            "application/epub+zip",
            // Excel
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.oasis.opendocument.spreadsheet",
            // PowerPoint
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.oasis.opendocument.presentation"
    );

    /**
     * Upload Ảnh (max 5MB)
     */
    @Override
    public String uploadImage(MultipartFile file, String folder) {
        validateFile(file, 5 * 1024 * 1024, IMAGE, ErrorCode.INVALID_FILE_TYPE);
        return executeUpload(file, folder);
    }

    /**
     * Upload Video (max 100MB)
     */
    @Override
    public String uploadVideo(MultipartFile file, String folder) {
        validateFile(file, 100 * 1024 * 1024, VIDEO, ErrorCode.INVALID_VIDEO_TYPE);
        return executeUpload(file, folder);
    }

    /**
     * Hàm upload gốc (Old uploadFile)
     */
    @Override
    public String uploadFile(MultipartFile file, String folder) {
        validateFile(file, 50 * 1024 * 1024, DOCUMENT, ErrorCode.INVALID_DOCUMENT_TYPE);
        return executeUpload(file, folder);
    }


    @Override
    public String uploadGeneratedImage(File file, String folder) {
        try (InputStream input = new FileInputStream(file)) {
            String objectName = folder + "/" + UUID.randomUUID() + "/" + safeFileName(file.getName());
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(input, file.length(), -1)
                    .contentType("image/jpeg")
                    .build());
            return objectName;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot upload generated image", e);
        }
    }

    @Override
    public String getPresignedUrl(String objectName) {
        if (objectName == null || objectName.isBlank()) return null;
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(expire)
                            .build()
            );
        } catch (Exception e) {
            log.error("Cannot create presigned URL for {}: {}", objectName, e.getMessage());
            return null;
        }
    }

    @Override
    public void deleteFile(String objectName) {
        if (objectName == null || objectName.isBlank()) return;
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("Deleted file: {}", objectName);
        } catch (Exception e) {
            log.error("Cannot delete file on MinIO: {}", objectName);
        }
    }

    private String executeUpload(MultipartFile file, String folder) {
        try {
            // Cấu trúc: folder/uuid/filename
            String fileName = folder + "/" + UUID.randomUUID() + "/" + safeFileName(file.getOriginalFilename());

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            // set 20MB , tự chia file lớn thành file nhỏ nhiều phần để load đữ liệu lên
                            .stream(file.getInputStream(), file.getSize(), 10 * 1024 * 1024)
                            .contentType(file.getContentType())
                            .build()
            );

            log.info("Uploaded: {}", fileName);
            return fileName;
        } catch (Exception e) {
            log.error("Error executing upload Minio: {}", e.getMessage());
            throw new RuntimeException("Error save: " + e.getMessage());
        }
    }

    /** Bỏ phần đường dẫn và ký tự lạ khỏi tên file do người dùng đặt, giữ lại chữ (kể cả tiếng Việt). */
    private String safeFileName(String originalName) {
        if (originalName == null || originalName.isBlank()) return "file";
        String baseName = originalName.substring(Math.max(originalName.lastIndexOf('/'), originalName.lastIndexOf('\\')) + 1);
        String cleaned = baseName.replaceAll("[^\\p{L}\\p{M}\\p{N}._ ()-]", "_");
        return cleaned.length() > 150 ? cleaned.substring(cleaned.length() - 150) : cleaned;
    }

    private void validateFile(MultipartFile file, long maxSize, List<String> allowedTypes, ErrorCode typeErrorCode) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_FILE_TYPE);
        }

        // Kiểm tra dung lượng
        if (file.getSize() > maxSize) {
            throw new AppException(ErrorCode.FILE_TOO_LARGE);
        }

        // Kiểm tra định dạng
        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new AppException(typeErrorCode);
        }
    }
}