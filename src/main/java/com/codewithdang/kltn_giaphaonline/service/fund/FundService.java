package com.codewithdang.kltn_giaphaonline.service.fund;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.FundTransactionReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FundSummaryRes;
import com.codewithdang.kltn_giaphaonline.dto.response.FundTransactionRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.BaseEntity;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.entity.FundTransaction;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FundTransactionRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Thành viên nào cũng xem được sổ quỹ (công khai trong họ); ghi sổ cần quyền {@code FUND_MANAGE}. */
@Service
@RequiredArgsConstructor
public class FundService {

    private static final int TOP_CONTRIBUTORS = 20;

    private final FundTransactionRepo fundRepo;
    private final FamilyAccessGuard familyAccessGuard;
    private final PageMapper pageMapper;

    @Transactional(readOnly = true)
    public PageResponse<FundTransactionRes> list(Long familyId, Integer fundType, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<FundTransaction> page = fundRepo.search(familyId, fundType, pageable);
        return pageMapper.toPageResponse(page, this::toRes);
    }

    @Transactional(readOnly = true)
    public FundSummaryRes summary(Long familyId) {
        FamilyMember member = familyAccessGuard.requireMember(familyId);
        BigDecimal income = fundRepo.total(familyId, TypeConstants.Fund.INCOME);
        BigDecimal expense = fundRepo.total(familyId, TypeConstants.Fund.EXPENSE);
        return new FundSummaryRes(income, expense, income.subtract(expense),
                fundRepo.contributors(familyId, PageRequest.of(0, TOP_CONTRIBUTORS)).stream()
                        .map(row -> new FundSummaryRes.Contributor((String) row[0], (BigDecimal) row[1]))
                        .toList(),
                familyAccessGuard.hasPermission(member, PermissionConstants.FUND_MANAGE));
    }

    @Transactional
    public FundTransactionRes create(Long familyId, FundTransactionReq req) {
        FamilyMember member = familyAccessGuard.require(familyId, PermissionConstants.FUND_MANAGE);
        FundTransaction entry = FundTransaction.builder()
                .familyId(familyId)
                .createdByAccountId(member.getAccountId())
                .build();
        return toRes(fundRepo.save(apply(entry, req)));
    }

    @Transactional
    public FundTransactionRes update(Long familyId, Long id, FundTransactionReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.FUND_MANAGE);
        return toRes(fundRepo.save(apply(entryOf(familyId, id), req)));
    }

    @Transactional
    public void delete(Long familyId, Long id) {
        familyAccessGuard.require(familyId, PermissionConstants.FUND_MANAGE);
        FundTransaction entry = entryOf(familyId, id);
        entry.setIsActive(BaseEntity.INACTIVE);
        fundRepo.save(entry);
    }

    private FundTransaction entryOf(Long familyId, Long id) {
        return fundRepo.findById(id)
                .filter(e -> e.getFamilyId().equals(familyId) && e.getIsActive() == BaseEntity.ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.FUND_NOT_FOUND));
    }

    private FundTransaction apply(FundTransaction entry, FundTransactionReq req) {
        entry.setFundType(req.fundType());
        entry.setAmount(req.amount());
        entry.setPersonName(req.personName().trim());
        entry.setContent(req.content());
        entry.setEntryDate(req.entryDate());
        return entry;
    }

    private FundTransactionRes toRes(FundTransaction e) {
        return new FundTransactionRes(e.getFundTransactionId(), e.getFundType(), e.getAmount(), e.getPersonName(),
                e.getContent(), e.getEntryDate());
    }
}
