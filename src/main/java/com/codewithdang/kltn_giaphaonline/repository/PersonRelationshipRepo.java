package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.PersonRelationship;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRelationshipRepo extends JpaRepository<PersonRelationship, Long> {

    @Query("SELECT pr FROM PersonRelationship pr WHERE pr.personId = :personId OR pr.partnerId = :personId")
    List<PersonRelationship> findAllByPersonId(@Param("personId") Long personId);

    @Modifying
    @Query("DELETE FROM PersonRelationship pr WHERE pr.personId IN :personIds OR pr.partnerId IN :personIds")
    void deleteAllByPersonIds(@Param("personIds") Collection<Long> personIds);

    List<PersonRelationship> findAllByPersonIdIn(Collection<Long> personIds);
}
