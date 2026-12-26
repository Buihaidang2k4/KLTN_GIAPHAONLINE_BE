package com.codewithdang.kltn_giaphaonline.service.assembler;

import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelinePreparationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelineRes;
import com.codewithdang.kltn_giaphaonline.entity.Ceremony;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimeline;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyMapper;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyTimelineMapper;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyTimelinePreparationMapper;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyTimelinePreparationRepo;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyTimelineRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Dựng phong tục -> bước thực hiện -> vật phẩm chuẩn bị bằng tối đa hai truy vấn phụ. */
@Component
@RequiredArgsConstructor
public class CeremonyViewAssembler {

    private final CeremonyTimelineRepo timelineRepo;
    private final CeremonyTimelinePreparationRepo preparationRepo;
    private final CeremonyMapper ceremonyMapper;
    private final CeremonyTimelineMapper timelineMapper;
    private final CeremonyTimelinePreparationMapper preparationMapper;

    public CeremonyRes toRes(Ceremony ceremony) {
        return toResList(List.of(ceremony)).getFirst();
    }

    public List<CeremonyRes> toResList(List<Ceremony> ceremonies) {
        if (ceremonies.isEmpty()) return List.of();
        List<CeremonyTimeline> timelines = timelineRepo
                .findAllByCeremonyIdInOrderByStepOrder(Lookups.idsOf(ceremonies, Ceremony::getCeremonyId));
        Map<Long, List<CeremonyTimelineRes>> timelinesOfCeremony = toTimelineResList(timelines).stream()
                .collect(Collectors.groupingBy(CeremonyTimelineRes::getCeremonyId));
        return ceremonies.stream()
                .map(ceremony -> ceremonyMapper.toRes(ceremony, new LinkedHashSet<>(
                        timelinesOfCeremony.getOrDefault(ceremony.getCeremonyId(), List.of()))))
                .toList();
    }

    public CeremonyTimelineRes toTimelineRes(CeremonyTimeline timeline) {
        return toTimelineResList(List.of(timeline)).getFirst();
    }

    public List<CeremonyTimelineRes> toTimelineResList(List<CeremonyTimeline> timelines) {
        if (timelines.isEmpty()) return List.of();
        Map<Long, Set<CeremonyTimelinePreparationRes>> preparationsOfTimeline = preparationRepo
                .findAllByTimelineIdInOrderByPreparationId(Lookups.idsOf(timelines, CeremonyTimeline::getTimelineId))
                .stream()
                .map(preparationMapper::toRes)
                .collect(Collectors.groupingBy(CeremonyTimelinePreparationRes::getTimelineId,
                        Collectors.toCollection(LinkedHashSet::new)));
        return timelines.stream()
                .map(timeline -> timelineMapper.toRes(timeline,
                        preparationsOfTimeline.getOrDefault(timeline.getTimelineId(), Set.of())))
                .toList();
    }
}
