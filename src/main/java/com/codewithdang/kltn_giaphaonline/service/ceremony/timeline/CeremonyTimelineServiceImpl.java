package com.codewithdang.kltn_giaphaonline.service.ceremony.timeline;

import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.assembler.CeremonyViewAssembler;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelineReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelineRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Ceremony;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimeline;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyTimelineMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyRepo;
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
public class CeremonyTimelineServiceImpl implements CeremonyTimelineService {
    CeremonyViewAssembler ceremonyViews;
    FamilyDataCleaner familyDataCleaner;
    CeremonyTimelineRepo ceremonyTimelineRepo;
    CeremonyTimelineMapper timelineMapper;
    CeremonyRepo ceremonyRepo;
    PageMapper pageMapper;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public CeremonyTimelineRes createCeremonyTimeline(Long ceremonyId, CeremonyTimelineReq req) {
        Ceremony ceremony = getCeremony(ceremonyId);
        requireManage(ceremony);

        // tinh step lon nhat
        Integer maxOrder = ceremonyTimelineRepo.findMaxStepOrderByCeremonyId(ceremony.getCeremonyId());
        int nextOrder = (maxOrder == null) ? 1 : maxOrder + 1;

        // gan gia tri
        CeremonyTimeline timeline = timelineMapper.toEntity(req);
        timeline.setCeremonyId(ceremony.getCeremonyId());
        timeline.setStepOrder(nextOrder);

        log.info("Creating timeline step {} for ceremony {}", nextOrder, ceremonyId);
        ceremonyTimelineRepo.save(timeline);

        return ceremonyViews.toTimelineRes(timeline);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyTimelineRes> getCeremonyTimelineList(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FAMILY_DATA_VIEW), true);

        Page<CeremonyTimeline> timelinePage = ceremonyTimelineRepo.findAll(pageable);

        return pageMapper.toPageResponse(timelinePage, ceremonyViews.toTimelineResList(timelinePage.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyTimelineRes> getCeremonyTimelineByCeremonyId(Pageable pageable, Long ceremonyId) {
        familyAccessGuard.requireMember(getCeremony(ceremonyId).getFamilyId());
        Page<CeremonyTimeline> timelinePage = ceremonyTimelineRepo.findAllByCeremonyId(ceremonyId, pageable);

        return pageMapper.toPageResponse(timelinePage, ceremonyViews.toTimelineResList(timelinePage.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public CeremonyTimelineRes getCeremonyTimelineById(Long timelineId) {
        CeremonyTimeline ceremonyTimeline = getTimeline(timelineId);
        familyAccessGuard.requireMember(getCeremony(ceremonyTimeline.getCeremonyId()).getFamilyId());
        return ceremonyViews.toTimelineRes(ceremonyTimeline);
    }

    @Override
    @Transactional
    public CeremonyTimelineRes updateCeremonyTimeline(Long timelineId, CeremonyTimelineReq req) {
        CeremonyTimeline ceremonyTimeline = getTimeline(timelineId);
        requireManage(getCeremony(ceremonyTimeline.getCeremonyId()));

        timelineMapper.updateEntity(req, ceremonyTimeline);
        ceremonyTimelineRepo.save(ceremonyTimeline);
        return ceremonyViews.toTimelineRes(ceremonyTimeline);
    }

    @Override
    @Transactional
    public void deleteCeremonyTimelineById(Long timelineId) {
        // 1. find step need remove
        CeremonyTimeline ceremonyTimeline = getTimeline(timelineId);
        requireManage(getCeremony(ceremonyTimeline.getCeremonyId()));

        Long ceremonyId = ceremonyTimeline.getCeremonyId();
        int deletedOrder = ceremonyTimeline.getStepOrder();

        // 2. delete step
        familyDataCleaner.deleteTimelines(List.of(timelineId));

        // shift order down
        ceremonyTimelineRepo.shiftOrdersDown(ceremonyId, deletedOrder);
        log.info("Deleted timeline step {} and shifted subsequent steps for ceremony {}", deletedOrder, ceremonyId);
    }

    // ==================== helpers ====================

    private Ceremony getCeremony(Long ceremonyId) {
        return ceremonyRepo.findById(ceremonyId)
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_NOT_EXISTED));
    }

    private CeremonyTimeline getTimeline(Long timelineId) {
        return ceremonyTimelineRepo.findById(timelineId)
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_TIMELINE_NOT_EXISTED));
    }

    private void requireManage(Ceremony ceremony) {
        familyAccessGuard.require(ceremony.getFamilyId(), PermissionConstants.CEREMONY_MANAGE);
    }
}
