package com.codewithdang.kltn_giaphaonline.service.tree.person;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.tree.support.PersonFamilyResolver;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.entity.PersonRelationship;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.PersonRelationshipRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PersonRelationshipServiceImpl implements PersonRelationshipService {
    PersonFamilyResolver familyResolver;

    PersonRepo personRepo;
    PersonRelationshipRepo relationshipRepo;
    FamilyAccessGuard familyAccessGuard;

    /**
     * Nối hai người đã có trên cây thành một cặp. Không cho tự nối chính mình,
     * nối người khác dòng họ hoặc tạo trùng một cặp đã tồn tại.
     */
    @Override
    @Transactional
    public void addRelationship(Long personId, Long partnerId, Integer relationType) {
        Person person = getPerson(personId);
        Person partner = getPerson(partnerId);
        Long familyId = familyResolver.familyIdOf(person);
        familyAccessGuard.require(familyId, PermissionConstants.RELATIONSHIP_MANAGE);

        boolean alreadyLinked = relationshipRepo.findAllByPersonId(personId).stream()
                .anyMatch(rel -> partnerId.equals(rel.getPersonId()) || partnerId.equals(rel.getPartnerId()));
        if (personId.equals(partnerId) || !familyId.equals(familyResolver.familyIdOf(partner)) || alreadyLinked) {
            throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
        }

        relationshipRepo.save(PersonRelationship.builder()
                .personId(personId)
                .partnerId(partnerId)
                .relationType(parseType(relationType))
                .isPrimary(true)
                .build());
    }

    @Override
    @Transactional
    public void updateRelationship(Long personId, Long partnerId, Integer relationType) {
        familyAccessGuard.require(familyResolver.familyIdOf(getPerson(personId)),
                PermissionConstants.RELATIONSHIP_MANAGE);
        PersonRelationship relationship = relationshipRepo.findAllByPersonId(personId).stream()
                .filter(rel -> partnerId.equals(rel.getPersonId()) || partnerId.equals(rel.getPartnerId()))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_RELATIONSHIP_NOT_FOUND));
        relationship.setRelationType(parseType(relationType));
        relationshipRepo.save(relationship);
    }

    @Override
    @Transactional
    public void removeRelationship(Long relationshipId) {
        PersonRelationship relationship = relationshipRepo.findById(relationshipId)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_RELATIONSHIP_NOT_FOUND));
        familyAccessGuard.require(familyResolver.familyIdOf(getPerson(relationship.getPersonId())),
                PermissionConstants.RELATIONSHIP_MANAGE);
        relationshipRepo.delete(relationship);
    }

    private Person getPerson(Long personId) {
        return personRepo.findById(personId)
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
    }

    private Integer parseType(Integer relationType) {
        try {
            if (TypeConstants.RelationType.nameOf(relationType) == null) {
            throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
        }
        return relationType;
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
        }
    }
}
