package com.codewithdang.kltn_giaphaonline.repository.query;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Tải cây gia phả bằng đúng hai câu query, thay cho việc lazy-load cha/mẹ từng người.
 */
@Mapper
public interface FamilyTreeQueryMapper {

    /** Mọi người trong nhánh cùng vợ/chồng ngoài nhánh, đã kèm tên cha và mẹ. */
    List<TreePersonRow> selectTreePersons(@Param("categoryId") Long categoryId);

    /** Các cặp quan hệ có ít nhất một người thuộc nhánh. */
    List<TreeRelationRow> selectTreeRelations(@Param("categoryId") Long categoryId);

    /** {@code candidateId} có phải chính {@code personId} hoặc tổ tiên (bất kỳ đời nào) của người đó không. */
    boolean isSelfOrAncestor(@Param("personId") Long personId, @Param("candidateId") Long candidateId);
}
