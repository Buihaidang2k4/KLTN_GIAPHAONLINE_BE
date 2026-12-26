package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.AlbumMedia;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumMediaRepo extends JpaRepository<AlbumMedia, Long> {

    @Query("""
            SELECT m FROM AlbumMedia m
            WHERE m.albumId = :albumId
              AND (:mediaType IS NULL OR m.mediaType = :mediaType)
            """)
    Page<AlbumMedia> searchMedia(@Param("albumId") Long albumId,
                                 @Param("mediaType") Integer mediaType,
                                 Pageable pageable);

    List<AlbumMedia> findAllByAlbumIdIn(Collection<Long> albumIds);

    @Modifying
    @Query("delete from AlbumMedia m where m.albumId in :albumIds")
    void deleteByAlbumIdIn(@Param("albumIds") Collection<Long> albumIds);
}
