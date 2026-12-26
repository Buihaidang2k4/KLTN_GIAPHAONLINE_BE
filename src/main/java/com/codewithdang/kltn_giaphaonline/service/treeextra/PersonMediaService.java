package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.PersonPhotoRes;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.entity.PersonMedia;
import com.codewithdang.kltn_giaphaonline.repository.PersonMediaRepo;
import com.codewithdang.kltn_giaphaonline.utils.Texts;

/** Album tư liệu riêng của từng người. */
@Service
@RequiredArgsConstructor
public class PersonMediaService {
    private static final String FOLDER = "person-media";

    private final TreeExtraAccess access;
    private final PersonMediaRepo mediaRepo;
    private final MinioService minioService;
    private final SubscriptionQuotaGuard quotaGuard;

    @Transactional(readOnly = true)
    public List<PersonPhotoRes> list(Long personId) {
        boolean writer = access.canWrite(access.member(personId).member());
        return mediaRepo.findAllByPersonIdOrderByCreatedAtDesc(personId).stream()
                .map(m -> new PersonPhotoRes(m.getId(), minioService.getPresignedUrl(m.getPath()), m.getCaption(), writer))
                .toList();
    }

    @Transactional
    public void add(Long personId, MultipartFile file, String caption) {
        TreeExtraAccess.Ctx ctx = access.member(personId);
        Long actorId = access.require(ctx.category(), PermissionConstants.NODE_WRITE).getAccountId();
        quotaGuard.requireStorage(ctx.category().getFamilyId(), file.getSize());

        PersonMedia media = new PersonMedia();
        media.setPersonId(personId);
        media.setCaption(Texts.cut(caption, 200));
        media.setCreatedBy(actorId);
        media.setFileSizeBytes(file.getSize());
        media.setPath(minioService.uploadImage(file, FOLDER));
        mediaRepo.save(media);
    }

    @Transactional
    public void delete(Long mediaId) {
        PersonMedia media = mediaRepo.findById(mediaId)
                .orElseThrow(() -> new AppException(ErrorCode.MEDIA_NOT_FOUND));
        access.require(access.member(media.getPersonId()).category(), PermissionConstants.NODE_WRITE);
        mediaRepo.delete(media);
        String path = media.getPath();
        TransactionUtils.afterCommit(() -> minioService.deleteFile(path));
    }
}
