package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Album;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepo extends JpaRepository<Album, Long> {

    Page<Album> findAlbumsByFamilyIdAndTitleContainingIgnoreCase(Long familyId, String keyword, Pageable pageable);

    List<Album> findAllByFamilyId(Long familyId);
}
