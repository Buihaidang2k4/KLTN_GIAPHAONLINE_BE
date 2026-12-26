package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.ProposalReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ProposalRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import com.codewithdang.kltn_giaphaonline.entity.PersonProposal;
import com.codewithdang.kltn_giaphaonline.repository.PersonProposalRepo;
import com.codewithdang.kltn_giaphaonline.utils.Texts;

/** Thành viên đề nghị sửa thông tin, người có quyền sửa cây duyệt rồi mới áp dụng. */
@Service
@RequiredArgsConstructor
public class ProposalService {
    /** Những trường được phép đề xuất và cách ghi vào hồ sơ. */
    private static final Map<String, BiConsumer<Person, String>> FIELDS = Map.of(
            "fullName", Person::setFullName,
            "birthDate", (person, value) -> person.setBirthDate(parseDate(value)),
            "deathDate", (person, value) -> {
                person.setDeathDate(parseDate(value));
                person.setLifeStatus(StatusConstants.Life.DECEASED);
            },
            "originPlace", Person::setOriginPlace,
            "placeOfResidence", Person::setPlaceOfResidence,
            "phoneNumber", Person::setPhoneNumber,
            "biography", Person::setBiography);

    private final TreeExtraAccess access;
    private final PersonProposalRepo proposalRepo;
    private final PersonRepo personRepo;
    private final SecurityUtils securityUtils;
    private final ObjectMapper json;

    @Transactional
    public void create(Long personId, ProposalReq req) {
        TreeExtraAccess.Ctx ctx = access.member(personId);
        Map<String, String> changes = clean(req.changes());

        Account account = securityUtils.getCurrentAccount();
        PersonProposal proposal = new PersonProposal();
        proposal.setFamilyCategoryId(ctx.category().getFamilyCategoryId());
        proposal.setPersonId(personId);
        proposal.setAccountId(account.getAccountId());
        proposal.setAuthorName(account.getFullName());
        proposal.setNote(req.note());
        proposal.setStatus(StatusConstants.Proposal.PENDING);
        try {
            proposal.setChangesJson(json.writeValueAsString(changes));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        proposalRepo.save(proposal);
    }

    @Transactional(readOnly = true)
    public List<ProposalRes> pending(Long categoryId) {
        access.require(access.category(categoryId), PermissionConstants.NODE_WRITE);
        List<PersonProposal> proposals = proposalRepo.findAllByFamilyCategoryIdAndStatusOrderByCreatedAtDesc(
                categoryId, StatusConstants.Proposal.PENDING);
        Map<Long, Person> persons = Lookups.byId(personRepo, proposals, PersonProposal::getPersonId, Person::getPersonId);
        return proposals.stream()
                // Người đã bị xoá thì đề xuất tạm ẩn, khôi phục lại sẽ hiện
                .filter(p -> persons.containsKey(p.getPersonId()))
                .map(p -> new ProposalRes(p.getId(), p.getPersonId(), persons.get(p.getPersonId()).getFullName(),
                        p.getAuthorName(), p.getNote(), changesOf(p), p.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void review(Long proposalId, boolean approve) {
        PersonProposal proposal = proposalRepo.findById(proposalId)
                .orElseThrow(() -> new AppException(ErrorCode.PROPOSAL_NOT_FOUND));
        access.require(access.category(proposal.getFamilyCategoryId()), PermissionConstants.NODE_WRITE);
        if (proposal.getStatus() != StatusConstants.Proposal.PENDING) {
            throw new AppException(ErrorCode.PROPOSAL_INVALID);
        }
        proposal.setStatus(approve ? StatusConstants.Proposal.APPROVED : StatusConstants.Proposal.REJECTED);
        proposalRepo.save(proposal);
        if (!approve) return;

        Person person = personRepo.findById(proposal.getPersonId())
                .orElseThrow(() -> new AppException(ErrorCode.PERSON_NOT_FOUND));
        changesOf(proposal).forEach((field, value) -> FIELDS.get(field).accept(person, value));
        personRepo.save(person);
    }

    /** Bỏ trường lạ hoặc rỗng, cắt độ dài và kiểm tra ngày ngay lúc gửi. */
    private static Map<String, String> clean(Map<String, String> input) {
        Map<String, String> result = new LinkedHashMap<>();
        input.forEach((field, value) -> {
            if (FIELDS.containsKey(field) && value != null && !value.isBlank()) {
                result.put(field, Texts.cut(value.trim(), "biography".equals(field) ? 4000 : 250));
            }
        });
        if (result.isEmpty()) throw new AppException(ErrorCode.PROPOSAL_INVALID);
        if (result.containsKey("birthDate")) parseDate(result.get("birthDate"));
        if (result.containsKey("deathDate")) parseDate(result.get("deathDate"));
        return result;
    }

    private Map<String, String> changesOf(PersonProposal proposal) {
        try {
            return json.readValue(proposal.getChangesJson(), new TypeReference<LinkedHashMap<String, String>>() {
            });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new AppException(ErrorCode.PROPOSAL_INVALID);
        }
    }
}
