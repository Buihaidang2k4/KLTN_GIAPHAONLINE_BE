package com.codewithdang.kltn_giaphaonline.service.ceremony.preparation;

import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelinePreparationReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelinePreparationUpdateReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelinePreparationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimeline;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimelinePreparation;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyTimelinePreparationMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyTimelinePreparationRepo;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyTimelineRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CeremonyTimelinePreparationServiceImpl implements CeremonyTimelinePreparationService {
    CeremonyRepo ceremonyRepo;
    CeremonyTimelinePreparationRepo ceremonyTimelinePreparationRepo;
    CeremonyTimelinePreparationMapper timelinePreparationMapper;
    PageMapper pageMapper;
    CeremonyTimelineRepo ceremonyTimelineRepo;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public CeremonyTimelinePreparationRes createPreparation(Long timelineId, CeremonyTimelinePreparationReq req) {
        log.info("Creating preparation for timeline id: {}", timelineId);

        CeremonyTimeline ceremonyTimeline = getTimeline(timelineId);
        requireManage(ceremonyTimeline);

        CeremonyTimelinePreparation timelinePreparation = timelinePreparationMapper.toEntity(req);
        timelinePreparation.setTimelineId(timelineId);

        ceremonyTimelinePreparationRepo.save(timelinePreparation);
        return timelinePreparationMapper.toRes(timelinePreparation);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyTimelinePreparationRes> getPreparationList(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FAMILY_DATA_VIEW), true);

        Page<CeremonyTimelinePreparation> timelinePreparationPage = ceremonyTimelinePreparationRepo.findAll(pageable);

        return pageMapper.toPageResponse(
                timelinePreparationPage,
                timelinePreparationMapper::toRes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyTimelinePreparationRes> getPreparationByTimelineId(Pageable pageable, Long timelineId) {
        familyAccessGuard.requireMember(familyIdOf(getTimeline(timelineId)));
        Page<CeremonyTimelinePreparation> timelinePreparationPage =
                ceremonyTimelinePreparationRepo.findAllByTimelineId(timelineId, pageable);
        return pageMapper.toPageResponse(
                timelinePreparationPage,
                timelinePreparationMapper::toRes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CeremonyTimelinePreparationRes getPreparationById(Long preparationId) {
        CeremonyTimelinePreparation timelinePreparation = getPreparation(preparationId);
        familyAccessGuard.requireMember(familyIdOf(getTimeline(timelinePreparation.getTimelineId())));
        return timelinePreparationMapper.toRes(timelinePreparation);
    }

    @Override
    @Transactional
    public CeremonyTimelinePreparationRes updatePreparation(Long preparationId, CeremonyTimelinePreparationReq req) {
        log.info("Updating preparation id: {}", preparationId);
        CeremonyTimelinePreparation timelinePreparation = getPreparation(preparationId);
        requireManage(getTimeline(timelinePreparation.getTimelineId()));

        timelinePreparationMapper.updateEntity(req, timelinePreparation);
        ceremonyTimelinePreparationRepo.save(timelinePreparation);
        return timelinePreparationMapper.toRes(timelinePreparation);
    }

    @Override
    @Transactional
    public void deletePreparationById(Long preparationId) {
        log.info("Deleting preparation id: {}", preparationId);
        CeremonyTimelinePreparation timelinePreparation = getPreparation(preparationId);
        requireManage(getTimeline(timelinePreparation.getTimelineId()));

        ceremonyTimelinePreparationRepo.delete(timelinePreparation);
    }

    // ==================== helpers ====================

    private CeremonyTimeline getTimeline(Long timelineId) {
        return ceremonyTimelineRepo.findById(timelineId)
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_TIMELINE_NOT_EXISTED));
    }

    private CeremonyTimelinePreparation getPreparation(Long preparationId) {
        return ceremonyTimelinePreparationRepo.findById(preparationId)
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_TIMELINE_PREPARATION_NOT_EXISTED));
    }

    private Long familyIdOf(CeremonyTimeline timeline) {
        return ceremonyRepo.findById(timeline.getCeremonyId())
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_NOT_EXISTED))
                .getFamilyId();
    }

    private void requireManage(CeremonyTimeline timeline) {
        familyAccessGuard.require(familyIdOf(timeline), PermissionConstants.CEREMONY_MANAGE);
    }
}
