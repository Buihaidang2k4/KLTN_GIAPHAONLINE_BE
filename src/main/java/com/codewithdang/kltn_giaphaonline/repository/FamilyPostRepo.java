package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyPost;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyPostRepo extends JpaRepository<FamilyPost, Long> {

    /**
     * Danh sách bài chưa xoá của một dòng họ. Người không quản lý bài viết ({@code canSeeAll = false}) chỉ thấy bài
     * đã xuất bản và bài do chính mình viết. Từ khoá khớp tiêu đề hoặc tên người đăng.
     */
    @Query("""
            SELECT p FROM FamilyPost p
            WHERE p.familyId = :familyId
              AND p.deletedAt IS NULL
              AND (:categoryId IS NULL OR p.categoryId = :categoryId)
              AND (:status IS NULL OR p.status = :status)
              AND (:canSeeAll = TRUE
                   OR p.status = 2
                   OR p.createdByAccountId = :viewerId)
              AND (:keyword = ''
                   OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR p.createdByAccountId IN (SELECT a.accountId FROM Account a
                                               WHERE LOWER(a.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))))
            """)
    Page<FamilyPost> search(@Param("familyId") Long familyId,
                            @Param("categoryId") Long categoryId,
                            @Param("status") Integer status,
                            @Param("keyword") String keyword,
                            @Param("canSeeAll") boolean canSeeAll,
                            @Param("viewerId") Long viewerId,
                            Pageable pageable);

    List<FamilyPost> findAllByFamilyId(Long familyId);

    @Modifying
    @Query("update FamilyPost p set p.categoryId = null where p.categoryId = :categoryId")
    void clearCategory(@Param("categoryId") Long categoryId);

    @Modifying
    @Query("delete from FamilyPost p where p.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
