package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FundTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface FundTransactionRepo extends JpaRepository<FundTransaction, Long> {

    @Query("SELECT f FROM FundTransaction f WHERE f.familyId = :familyId AND f.isActive = 1 "
            + "AND (:fundType IS NULL OR f.fundType = :fundType)")
    Page<FundTransaction> search(@Param("familyId") Long familyId, @Param("fundType") Integer fundType,
                                 Pageable pageable);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FundTransaction f "
            + "WHERE f.familyId = :familyId AND f.isActive = 1 AND f.fundType = :fundType")
    BigDecimal total(@Param("familyId") Long familyId, @Param("fundType") Integer fundType);

    /** Bảng công đức: [tên, tổng đóng góp]. */
    @Query("SELECT f.personName, SUM(f.amount) FROM FundTransaction f "
            + "WHERE f.familyId = :familyId AND f.isActive = 1 AND f.fundType = 1 "
            + "GROUP BY f.personName ORDER BY SUM(f.amount) DESC")
    List<Object[]> contributors(@Param("familyId") Long familyId, Pageable top);

    @Modifying
    @Query("DELETE FROM FundTransaction f WHERE f.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
