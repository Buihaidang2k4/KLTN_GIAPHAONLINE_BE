package com.codewithdang.kltn_giaphaonline.service.account;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.request.ChangeStatusLockReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.request.ChangePasswordAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountDetailsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface AccountService {

    AccountRes createAccount(CreateAccountReq req, List<RoleDTO> roles);

    void changePassword(Long accountId, ChangePasswordAccountReq req);

    void updateAccount(Long accountId, UpdateAccountReq accountReq, List<RoleDTO> roles);

    // lock / unlock
    AccountRes updateAccountStatus(Long accountId, ChangeStatusLockReq req, List<RoleDTO> roles);

    void softDeleteAccount(Long accountId, List<RoleDTO> roles); // soft delete

    void hardDeleteAccount(Long accountId, List<RoleDTO> roles);

    void addRole(Long accountId, String roleName, List<RoleDTO> roles);

    void removeRole(Long accountId, String roleName, List<RoleDTO> roles);

    void changeAvatar(Long accountId, MultipartFile avatarFile, List<RoleDTO> roles);

    PageResponse<AccountRes> getAccounts(String keyword, Integer status, Pageable pageable, List<RoleDTO> roles); // admin

    AccountRes getAccountById(Long accountId, List<RoleDTO> roles);

    AccountDetailsRes getMyInfo();
}
