package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Article;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleRepo extends JpaRepository<Article, Long> {

    boolean existsBySlug(String slug);

    boolean existsByArticleCategoryId(Long articleCategoryId);

    Optional<Article> findBySlug(String slug);

    /** Tăng lượt xem bằng một câu UPDATE để không mất lượt khi nhiều người đọc cùng lúc. */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Article a SET a.viewCount = COALESCE(a.viewCount, 0) + 1 WHERE a.articleId = :articleId")
    void increaseViewCount(@Param("articleId") Long articleId);

    @Query("""
            SELECT a FROM Article a
            WHERE a.deletedAt IS NULL
              AND (:keyword IS NULL OR :keyword = '' OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR a.status = :status)
              AND (:categoryId IS NULL OR a.articleCategoryId = :categoryId)
            """)
    Page<Article> search(@Param("keyword") String keyword,
                         @Param("status") Integer status,
                         @Param("categoryId") Long categoryId,
                         Pageable pageable);
}
