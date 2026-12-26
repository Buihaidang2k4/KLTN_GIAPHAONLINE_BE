package com.codewithdang.kltn_giaphaonline.service.tree.grave;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.GraveReq;
import com.codewithdang.kltn_giaphaonline.dto.response.GraveMarkerRes;
import com.codewithdang.kltn_giaphaonline.dto.response.GraveOptionsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.GraveRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.LunarSolarConverter;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Phần mộ của người đã mất: toạ độ, mô tả đường đi và ảnh. */
@Service
@RequiredArgsConstructor
public class GraveService {

    private static final String FOLDER = "graves";

    private final FamilyAccessGuard familyAccessGuard;
    private final FamilyCategoryRepo familyCategoryRepo;
    private final PersonRepo personRepo;
    private final MinioService minioService;
    private final PageMapper pageMapper;

    @Transactional(readOnly = true)
    public PageResponse<GraveRes> list(Long familyId, String keyword, Long generation, Boolean pinned,
                                       Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        List<Long> categoryIds = categoryIds(familyId);
        Page<Person> page = categoryIds.isEmpty() ? Page.empty(pageable)
                : personRepo.searchGraves(categoryIds, StatusConstants.Life.DECEASED, pattern(keyword),
                generation, pinned, pageable);
        return pageMapper.toPageResponse(page, this::toRes);
    }

    /** Mọi mộ đã ghim khớp bộ lọc (không phân trang) để vẽ lên bản đồ. */
    @Transactional(readOnly = true)
    public List<GraveMarkerRes> markers(Long familyId, String keyword, Long generation, Boolean pinned) {
        familyAccessGuard.requireMember(familyId);
        List<Long> categoryIds = categoryIds(familyId);
        if (categoryIds.isEmpty()) return List.of();
        return personRepo.findGraves(categoryIds, StatusConstants.Life.DECEASED, pattern(keyword), generation, pinned)
                .stream()
                .filter(p -> p.getGraveLatitude() != null && p.getGraveLongitude() != null)
                .map(p -> new GraveMarkerRes(p.getPersonId(), p.getFullName(),
                        p.getGraveLatitude(), p.getGraveLongitude()))
                .toList();
    }

    @Transactional(readOnly = true)
    public GraveOptionsRes options(Long familyId) {
        FamilyMember member = familyAccessGuard.requireMember(familyId);
        List<Long> categoryIds = categoryIds(familyId);
        List<Person> deceased = categoryIds.isEmpty() ? List.of()
                : personRepo.findAllByFamilyCategoryIdIn(categoryIds).stream()
                .filter(this::isDeceased)
                .sorted(Comparator.comparing(Person::getGeneration, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return new GraveOptionsRes(
                familyAccessGuard.hasPermission(member, PermissionConstants.NODE_WRITE),
                deceased.stream().filter(this::hasGrave).map(Person::getGeneration)
                        .filter(Objects::nonNull).distinct().toList(),
                deceased.stream().filter(p -> !hasGrave(p))
                        .map(p -> new GraveOptionsRes.Candidate(p.getPersonId(), p.getFullName(), p.getGeneration()))
                        .toList());
    }

    @Transactional
    public GraveRes update(Long familyId, Long personId, GraveReq req) {
        Person person = editable(familyId, personId);
        boolean pinned = req.latitude() != null && req.longitude() != null;
        if (!pinned && (req.latitude() != null || req.longitude() != null)) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
        person.setGraveLatitude(req.latitude());
        person.setGraveLongitude(req.longitude());
        person.setGraveLocation(req.location() == null || req.location().isBlank() ? null : req.location().trim());
        if (!hasGrave(person)) {
            throw new AppException(ErrorCode.GRAVE_EMPTY);
        }
        return toRes(personRepo.save(person));
    }

    @Transactional
    public GraveRes updateImage(Long familyId, Long personId, MultipartFile image) {
        Person person = editable(familyId, personId);
        String oldPath = person.getGraveImagePath();
        person.setGraveImagePath(minioService.uploadImage(image, FOLDER));
        if (oldPath != null) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(oldPath));
        }
        return toRes(personRepo.save(person));
    }

    /** Xoá thông tin phần mộ, người vẫn còn trong cây gia phả. */
    @Transactional
    public void delete(Long familyId, Long personId) {
        Person person = editable(familyId, personId);
        String imagePath = person.getGraveImagePath();
        person.setGraveLatitude(null);
        person.setGraveLongitude(null);
        person.setGraveLocation(null);
        person.setGraveImagePath(null);
        personRepo.save(person);
        if (imagePath != null) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(imagePath));
        }
    }

    private boolean isDeceased(Person p) {
        return Integer.valueOf(StatusConstants.Life.DECEASED).equals(p.getLifeStatus());
    }

    private boolean hasGrave(Person p) {
        return p.getGraveLatitude() != null || p.getGraveImagePath() != null
                || (p.getGraveLocation() != null && !p.getGraveLocation().isBlank());
    }

    private String pattern(String keyword) {
        return "%" + (keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT)) + "%";
    }

    private Person editable(Long familyId, Long personId) {
        familyAccessGuard.require(familyId, PermissionConstants.NODE_WRITE);
        List<Long> categoryIds = categoryIds(familyId);
        return personRepo.findById(personId)
                .filter(p -> categoryIds.contains(p.getFamilyCategoryId()))
                .filter(this::isDeceased)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
    }

    private List<Long> categoryIds(Long familyId) {
        return Lookups.idsOf(familyCategoryRepo.findAllByFamilyId(familyId), FamilyCategory::getFamilyCategoryId);
    }

    private GraveRes toRes(Person p) {
        String memorial = null;
        if (p.getDeathDate() != null) {
            int[] lunar = LunarSolarConverter.solarToLunar(p.getDeathDate());
            memorial = lunar[0] + "/" + lunar[1];
        }
        return new GraveRes(p.getPersonId(), p.getFullName(), p.getGeneration(), p.getDeathDate(), memorial,
                p.getGraveLocation(), p.getGraveLatitude(), p.getGraveLongitude(),
                p.getGraveImagePath() == null ? null : minioService.getPresignedUrl(p.getGraveImagePath()));
    }
}
