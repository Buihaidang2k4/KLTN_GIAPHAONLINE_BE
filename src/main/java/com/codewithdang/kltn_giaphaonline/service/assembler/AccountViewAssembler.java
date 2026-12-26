package com.codewithdang.kltn_giaphaonline.service.assembler;

import com.codewithdang.kltn_giaphaonline.dto.response.AccountDetailsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountRes;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import com.codewithdang.kltn_giaphaonline.mapper.AccountMapper;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRoleRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Ghép tài khoản với vai trò và các dòng họ sở hữu. */
@Component
@RequiredArgsConstructor
public class AccountViewAssembler {

    private final AccountRoleRepo accountRoleRepo;
    private final FamilyRepo familyRepo;
    private final RoleViewAssembler roleViews;
    private final AccountMapper accountMapper;
    private final FamilyMapper familyMapper;

    public AccountRes toRes(Account account) {
        return toResList(List.of(account)).getFirst();
    }

    /** Một trang tài khoản chỉ tốn số truy vấn cố định cho phần vai trò. */
    public List<AccountRes> toResList(List<Account> accounts) {
        if (accounts.isEmpty()) return List.of();
        List<AccountRole> links = accountRoleRepo.findAllByAccountIdIn(Lookups.idsOf(accounts, Account::getAccountId));
        Map<String, RoleRes> roles = roleViews.toResByRoleNames(Lookups.idsOf(links, AccountRole::getRoleName));
        Map<Long, List<RoleRes>> rolesOfAccount = links.stream()
                .filter(link -> roles.containsKey(link.getRoleName()))
                .collect(Collectors.groupingBy(AccountRole::getAccountId,
                        Collectors.mapping(link -> roles.get(link.getRoleName()), Collectors.toList())));
        return accounts.stream()
                .map(account -> accountMapper.toRes(account,
                        rolesOfAccount.getOrDefault(account.getAccountId(), List.of())))
                .toList();
    }

    public AccountDetailsRes toDetailsRes(Account account) {
        List<String> roleNames = accountRoleRepo.findAllByAccountId(account.getAccountId()).stream()
                .map(AccountRole::getRoleName)
                .filter(Objects::nonNull)
                .toList();
        Set<RoleRes> roles = new LinkedHashSet<>(roleViews.toResByRoleNames(roleNames).values());
        Set<FamilyRes> families = familyRepo.findAllByOwnerAccountId(account.getAccountId()).stream()
                .map(familyMapper::toRes)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return accountMapper.toDetailsRes(account, roles, families);
    }
}
