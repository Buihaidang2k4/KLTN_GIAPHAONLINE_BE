package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;

/**
 * Cột dùng chung của mọi bảng: {@code is_active} = 1 (đang hoạt động) hoặc 0 (ngừng).
 *
 * <p>Bảng đã có sẵn cột trạng thái riêng (tài khoản, thành viên, lời mời...) ghi đè
 * {@link #lifecycleActive()} để {@code is_active} luôn khớp với trạng thái đó.</p>
 */
@MappedSuperclass
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class BaseEntity {

    public static final int ACTIVE = 1;
    public static final int INACTIVE = 0;

    @Column(name = "is_active", nullable = false)
    @ColumnDefault("1")
    @Check(constraints = "is_active in (0, 1)")
    Integer isActive = ACTIVE;

    /** {@code null} nghĩa là bảng không suy ra được từ trạng thái nào, giữ nguyên giá trị đang đặt. */
    protected Boolean lifecycleActive() {
        return null;
    }

    @PrePersist
    @PreUpdate
    private void syncActiveFlag() {
        Boolean running = lifecycleActive();
        if (running != null) {
            isActive = running ? ACTIVE : INACTIVE;
        }
    }
}
