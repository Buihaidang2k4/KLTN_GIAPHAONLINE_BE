package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Person;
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
public interface PersonRepo extends JpaRepository<Person, Long> {

    /** Một người có phần mộ khi đã lưu ít nhất toạ độ, mô tả vị trí hoặc ảnh. */
    String GRAVE_FILTER = "p.familyCategoryId IN :categoryIds AND p.lifeStatus = :deceased "
            + "AND (p.graveLatitude IS NOT NULL OR p.graveLocation IS NOT NULL OR p.graveImagePath IS NOT NULL) "
            + "AND (LOWER(COALESCE(p.fullName, '')) LIKE :pattern "
            + "     OR LOWER(COALESCE(p.graveLocation, '')) LIKE :pattern) "
            + "AND (:generation IS NULL OR p.generation = :generation) "
            + "AND (:pinned IS NULL OR (:pinned = TRUE AND p.graveLatitude IS NOT NULL) "
            + "     OR (:pinned = FALSE AND p.graveLatitude IS NULL))";

    @Query("SELECT p FROM Person p WHERE " + GRAVE_FILTER)
    Page<Person> searchGraves(@Param("categoryIds") Collection<Long> categoryIds, @Param("deceased") Integer deceased,
                              @Param("pattern") String pattern, @Param("generation") Long generation,
                              @Param("pinned") Boolean pinned, Pageable pageable);

    @Query("SELECT p FROM Person p WHERE " + GRAVE_FILTER)
    List<Person> findGraves(@Param("categoryIds") Collection<Long> categoryIds, @Param("deceased") Integer deceased,
                            @Param("pattern") String pattern, @Param("generation") Long generation,
                            @Param("pinned") Boolean pinned);

    List<Person> findAllByFamilyCategoryId(Long familyCategoryId);

    boolean existsByFatherId(Long fatherId);

    boolean existsByMotherId(Long motherId);

    List<Person> findAllByFamilyCategoryIdIn(Collection<Long> familyCategoryIds);

    @Modifying
    @Query("update Person p set p.fatherId = null where p.fatherId in :personIds")
    void detachFather(@Param("personIds") Collection<Long> personIds);

    @Modifying
    @Query("update Person p set p.motherId = null where p.motherId in :personIds")
    void detachMother(@Param("personIds") Collection<Long> personIds);

    @Modifying
    @Query("update Person p set p.rootPersonId = null where p.rootPersonId in :personIds")
    void detachRootPerson(@Param("personIds") Collection<Long> personIds);

    @Modifying
    @Query("delete from Person p where p.personId in :personIds")
    void deleteByPersonIdIn(@Param("personIds") Collection<Long> personIds);

    List<Person> findAllByLifeStatusAndDeathDateIsNotNull(Integer lifeStatus);
}
