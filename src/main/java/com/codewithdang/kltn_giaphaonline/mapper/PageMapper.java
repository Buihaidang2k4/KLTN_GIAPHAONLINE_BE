package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

@Mapper(componentModel = "spring")
public interface PageMapper {

    default <E, D> PageResponse<D> toPageResponse(
            Page<E> page,
            Function<E, D> mapper
    ) {
        return toPageResponse(page, page.getContent().stream().map(mapper).toList());
    }

    /** Dùng khi cả trang được dựng một lượt (nạp dữ liệu liên kết theo lô); {@code items} cùng thứ tự với trang. */
    default <D> PageResponse<D> toPageResponse(Page<?> page, List<D> items) {
        return PageResponse.<D>builder()
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .sortBy(page.getSort().stream().findFirst().map(Sort.Order::getProperty).orElse(null))
                .sortDirection(page.getSort().stream().findFirst().map(o -> o.getDirection().name()).orElse(null))
                .items(items)
                .build();
    }
}

