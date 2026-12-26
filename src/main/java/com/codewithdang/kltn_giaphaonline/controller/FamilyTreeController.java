package com.codewithdang.kltn_giaphaonline.controller;

import jakarta.validation.Valid;
import com.codewithdang.kltn_giaphaonline.dto.request.ChildrenReq;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.PersonReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyTreeNodeRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PersonRes;
import com.codewithdang.kltn_giaphaonline.service.tree.node.FamilyTreeService;
import com.codewithdang.kltn_giaphaonline.service.tree.person.PersonRelationshipService;
import com.codewithdang.kltn_giaphaonline.service.tree.person.PersonService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPath.FamilyTree.BASE)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Family Tree Management")
public class FamilyTreeController {

    PersonService personService;
    PersonRelationshipService relationshipService;
    FamilyTreeService familyTreeService;

    // ==================== Tree ====================

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.FamilyTree.CATEGORY_TREE)
    public ResponseEntity<ApiResponse<List<FamilyTreeNodeRes>>> getTree(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.GET_FAMILY_TREE_SUCCESS,
                familyTreeService.getTree(categoryId)));
    }

    // ==================== Person CRUD ====================

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.FamilyTree.CATEGORY_PERSONS, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<PersonRes>> createPerson(
            @PathVariable Long categoryId,
            @Valid @ModelAttribute PersonReq req) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.CREATE_PERSON_SUCCESS,
                personService.createPerson(categoryId, req)));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(value = ApiPath.FamilyTree.PERSON_BY_ID, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<PersonRes>> updatePerson(
            @PathVariable Long personId,
            @Valid @ModelAttribute PersonReq req) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.UPDATE_PERSON_SUCCESS,
                personService.updatePerson(personId, req)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.FamilyTree.PERSON_BY_ID)
    public ResponseEntity<ApiResponse<PersonRes>> getPersonById(
            @PathVariable Long personId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.GET_PERSON_SUCCESS,
                personService.getPersonById(personId)));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.FamilyTree.PERSON_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deletePerson(@PathVariable Long personId) {
        personService.deletePerson(personId);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.DELETE_PERSON_SUCCESS, null));
    }

    // ==================== Person Query ====================

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.FamilyTree.PERSON_PARTNERS)
    public ResponseEntity<ApiResponse<List<PersonRes>>> getPartners(
            @PathVariable Long personId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.GET_PARTNERS_SUCCESS,
                personService.getPartners(personId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.FamilyTree.PERSON_MOTHERS)
    public ResponseEntity<ApiResponse<List<PersonRes>>> getMothersByFatherId(
            @PathVariable Long fatherId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.GET_MOTHERS_SUCCESS,
                personService.getMothersByFatherId(fatherId)));
    }

    // ==================== Person Tree Actions ====================

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.FamilyTree.PERSON_ROOT, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<FamilyTreeNodeRes>> addRoot(
            @PathVariable Long personId,
            @Valid @ModelAttribute PersonReq req) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.ADD_ROOT_SUCCESS,
                personService.addRoot(personId, req)));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.FamilyTree.PERSON_PARTNER, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<FamilyTreeNodeRes>> addPartner(
            @PathVariable Long personId,
            @Valid @ModelAttribute PersonReq req) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.ADD_PARTNER_SUCCESS,
                personService.addPartner(personId, req)));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(value = ApiPath.FamilyTree.PERSON_CHILD, consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<FamilyTreeNodeRes>> addChild(
            @PathVariable Long personId,
            @Valid @ModelAttribute PersonReq req) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.ADD_CHILD_SUCCESS,
                personService.addChild(personId, req)));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.FamilyTree.PERSON_CHILDREN)
    public ResponseEntity<ApiResponse<List<Long>>> addChildren(
            @PathVariable Long personId,
            @Valid @RequestBody ChildrenReq req) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.ADD_CHILD_SUCCESS,
                personService.addChildren(personId, req)));
    }

    // ==================== Relationship ====================

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.FamilyTree.PERSON_RELATIONSHIPS)
    public ResponseEntity<ApiResponse<Void>> updateRelationship(
            @PathVariable Long personId,
            @RequestParam Long partnerId,
            @RequestParam Integer relationType) {
        relationshipService.updateRelationship(personId, partnerId, relationType);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.UPDATE_PERSON_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping(ApiPath.FamilyTree.PERSON_RELATIONSHIPS)
    public ResponseEntity<ApiResponse<Void>> addRelationship(
            @PathVariable Long personId,
            @RequestParam Long partnerId,
            @RequestParam Integer relationType) {
        relationshipService.addRelationship(personId, partnerId, relationType);
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.FamilyTree.ADD_RELATIONSHIP_SUCCESS, null));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.FamilyTree.RELATIONSHIP_BY_ID)
    public ResponseEntity<ApiResponse<Void>> removeRelationship(
            @PathVariable Long relationshipId) {
        relationshipService.removeRelationship(relationshipId);
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.FamilyTree.REMOVE_RELATIONSHIP_SUCCESS, null));
    }
}
