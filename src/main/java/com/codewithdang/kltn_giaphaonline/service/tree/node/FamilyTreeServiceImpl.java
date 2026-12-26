package com.codewithdang.kltn_giaphaonline.service.tree.node;

import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.query.FamilyTreeQueryMapper;
import com.codewithdang.kltn_giaphaonline.repository.query.TreePersonRow;
import com.codewithdang.kltn_giaphaonline.repository.query.TreeRelationRow;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.tree.support.FamilyTreeNodeFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyTreeServiceImpl implements FamilyTreeService {

    FamilyCategoryRepo familyCategoryRepo;
    FamilyTreeQueryMapper familyTreeQueryMapper;
    FamilyTreeNodeFactory nodeFactory;
    FamilyAccessGuard familyAccessGuard;

    /**
     * Dựng toàn bộ cây của một nhánh: gồm người trong nhánh và vợ/chồng ngoài nhánh,
     * sắp theo đời rồi theo tên.
     */
    @Override
    @Transactional(readOnly = true)
    public List<FamilyTreeNodeRes> getTree(Long familyCategoryId) {
        FamilyCategory category = familyCategoryRepo.findById(familyCategoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED));
        familyAccessGuard.requireMember(category.getFamilyId());
        return buildTree(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FamilyTreeNodeRes> buildTree(FamilyCategory category) {
        Long familyCategoryId = category.getFamilyCategoryId();
        long offset = category.getGenerationOffset() != null ? category.getGenerationOffset() : 1L;
        List<TreePersonRow> persons = familyTreeQueryMapper.selectTreePersons(familyCategoryId);

        Map<Long, List<Long>> partnerIds = new HashMap<>();
        Map<Long, List<FamilyTreeNodeRes.Partner>> relations = new HashMap<>();
        for (TreeRelationRow relation : familyTreeQueryMapper.selectTreeRelations(familyCategoryId)) {
            relations.computeIfAbsent(relation.getPersonId(), k -> new ArrayList<>())
                    .add(new FamilyTreeNodeRes.Partner(relation.getPartnerId(), relation.getRelationType()));
            relations.computeIfAbsent(relation.getPartnerId(), k -> new ArrayList<>())
                    .add(new FamilyTreeNodeRes.Partner(relation.getPersonId(), relation.getRelationType()));
            partnerIds.computeIfAbsent(relation.getPersonId(), k -> new ArrayList<>()).add(relation.getPartnerId());
            partnerIds.computeIfAbsent(relation.getPartnerId(), k -> new ArrayList<>()).add(relation.getPersonId());
        }

        Map<Long, List<Long>> childIds = new HashMap<>();
        for (TreePersonRow person : persons) {
            if (!person.isInFamily()) continue;
            if (person.getFatherId() != null) {
                childIds.computeIfAbsent(person.getFatherId(), k -> new ArrayList<>()).add(person.getPersonId());
            }
            if (person.getMotherId() != null) {
                childIds.computeIfAbsent(person.getMotherId(), k -> new ArrayList<>()).add(person.getPersonId());
            }
        }

        return persons.stream()
                .map(person -> nodeFactory.toNode(person,
                        partnerIds.getOrDefault(person.getPersonId(), List.of()),
                        childIds.getOrDefault(person.getPersonId(), List.of()),
                        offset))
                .peek(node -> node.setRelations(relations.getOrDefault(node.getId(), List.of())))
                .sorted(Comparator
                        .comparing(FamilyTreeNodeRes::getGeneration, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(FamilyTreeNodeRes::getPersonName, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
