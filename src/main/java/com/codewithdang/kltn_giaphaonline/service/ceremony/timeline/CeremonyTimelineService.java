package com.codewithdang.kltn_giaphaonline.service.ceremony.timeline;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelineReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelineRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface CeremonyTimelineService {
    CeremonyTimelineRes createCeremonyTimeline(Long ceremonyId, CeremonyTimelineReq req);

    PageResponse<CeremonyTimelineRes> getCeremonyTimelineList(Pageable pageable, List<RoleDTO> roles);

    PageResponse<CeremonyTimelineRes> getCeremonyTimelineByCeremonyId(Pageable pageable, Long ceremonyId);

    CeremonyTimelineRes getCeremonyTimelineById(Long timelineId);

    CeremonyTimelineRes updateCeremonyTimeline(Long timelineId, CeremonyTimelineReq req);

    void deleteCeremonyTimelineById(Long timelineId);
}
