package com.codewithdang.kltn_giaphaonline.utils;

import java.util.HashMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Nạp dữ liệu liên kết theo lô. Entity chỉ giữ ID của bảng khác, nên khi cần thông tin của bảng đó thì gom
 * toàn bộ ID lại và truy vấn MỘT lần; không gọi {@code findById} trong vòng lặp (tránh N+1).
 */
public final class Lookups {

    private Lookups() {
    }

    /**
     * Tải các bản ghi mà danh sách {@code rows} đang trỏ tới.
     *
     * @param repo       repository của bảng được trỏ tới
     * @param rows       các bản ghi đang giữ ID
     * @param foreignKey lấy ID liên kết từ mỗi bản ghi (null được bỏ qua)
     * @param idOf       lấy khoá chính của bản ghi tải về
     * @return map khoá chính -> bản ghi; tra bằng ID null hoặc ID không tồn tại đều trả null
     */
    public static <T, E, ID> Map<ID, E> byId(JpaRepository<E, ID> repo,
                                             Collection<T> rows,
                                             Function<T, ID> foreignKey,
                                             Function<E, ID> idOf) {
        List<ID> ids = idsOf(rows, foreignKey);
        Map<ID, E> result = new HashMap<>();
        if (!ids.isEmpty()) {
            repo.findAllById(ids).forEach(entity -> result.put(idOf.apply(entity), entity));
        }
        return result;
    }

    /** Danh sách ID khác null, không trùng, giữ thứ tự xuất hiện. */
    public static <T, ID> List<ID> idsOf(Collection<T> rows, Function<T, ID> idOf) {
        return rows.stream().map(idOf).filter(Objects::nonNull).distinct().toList();
    }
}
