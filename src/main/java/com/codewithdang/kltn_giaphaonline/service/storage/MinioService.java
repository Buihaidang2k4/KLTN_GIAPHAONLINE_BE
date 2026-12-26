package com.codewithdang.kltn_giaphaonline.service.storage;

import java.io.File;
import org.springframework.web.multipart.MultipartFile;

public interface MinioService {
    String uploadVideo(MultipartFile file, String folder);

    String uploadImage(MultipartFile file, String folder);

    String uploadFile(MultipartFile file, String folder);


    /** Lưu ảnh JPG do hệ thống tạo ra (vd ảnh bìa video). */
    String uploadGeneratedImage(File file, String folder);

    String getPresignedUrl(String objectName);

    void deleteFile(String objectName);
}
