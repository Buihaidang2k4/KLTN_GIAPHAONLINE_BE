package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.ChangePasswordAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.request.ChangeStatusLockReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateAccountReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountDetailsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountRes;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.account.AccountService;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ApiPath.Account.BASE)
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Account Management")
public class AccountController {
    SecurityUtils securityUtils;
    AccountService accountService;

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AccountRes>>> getAccounts(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) Integer status,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.GET_ACCOUNTS_SUCCESS,
                        accountService.getAccounts(keyword, status, pageable, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Account.BY_ID)
    public ResponseEntity<ApiResponse<AccountRes>> getAccountById(@PathVariable Long accountId) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.GET_ACCOUNT_SUCCESS, accountService.getAccountById(accountId, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Account.MY_INFO)
    ResponseEntity<ApiResponse<AccountDetailsRes>> getMyInfo() {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.GET_MY_INFO_SUCCESS, accountService.getMyInfo())
        );
    }


    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<AccountRes>> createAccount(@Valid @RequestBody CreateAccountReq req) {
        return ResponseEntity.status(201).body(
                ApiResponse.success(201, MessageKeys.Account.CREATE_ACCOUNT_SUCCESS, accountService.createAccount(req, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Account.CHANGE_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> changePass(
            @PathVariable Long accountId,
            @Valid @RequestBody ChangePasswordAccountReq req,
            HttpServletResponse response
    ) {
        accountService.changePassword(accountId, req);

        // Xóa cookie ngay trên trình duyệt hiện tại
        ResponseCookie clearAccess = ResponseCookie.from(ConstantUtils.ACCESS_TOKEN, "")
                .httpOnly(true).secure(true).sameSite("Strict").path("/").maxAge(0).build();
        ResponseCookie clearRefresh = org.springframework.http.ResponseCookie.from(com.codewithdang.kltn_giaphaonline.utils.ConstantUtils.REFRESH_TOKEN, "")
                .httpOnly(true).secure(true).sameSite("Strict").path("/").maxAge(0).build();

        response.addHeader(HttpHeaders.SET_COOKIE, clearAccess.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clearRefresh.toString());

        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.CHANGE_PASSWORD_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Account.BY_ID)
    public ResponseEntity<ApiResponse<Void>> updateAccount(@PathVariable Long accountId, @Valid @RequestBody UpdateAccountReq req) {
        accountService.updateAccount(accountId, req, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.UPDATE_ACCOUNT_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Account.CHANGE_STATUS_LOCK)
    public ResponseEntity<ApiResponse<AccountRes>> changeStatusLock(@PathVariable Long accountId, @Valid @RequestBody ChangeStatusLockReq req) {
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.UPDATE_ACCOUNT_STATUS_SUCCESS, accountService.updateAccountStatus(accountId, req, securityUtils.getCurrentRoles()))
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.Account.CHANGE_AVATAR)
    public ResponseEntity<ApiResponse<Void>> changeAvatar(@RequestParam Long accountId,
                                                   @RequestPart("file") MultipartFile file) {
        accountService.changeAvatar(accountId, file, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.UPDATE_AVATAR_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PostMapping(ApiPath.Account.ADD_ROLE)
    public ResponseEntity<ApiResponse<Void>> addRole(@RequestParam Long accountId, @RequestParam String roleName) {
        accountService.addRole(accountId, roleName, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.ADD_ROLE_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Account.REMOVE_ROLE)
    public ResponseEntity<ApiResponse<Void>> removeRoleFromAccount(@RequestParam Long accountId, @RequestParam String roleName) {
        accountService.removeRole(accountId, roleName, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.REMOVE_ROLE_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Account.SOFT_DELETE)
    public ResponseEntity<ApiResponse<Void>> softDeleteAccount(@PathVariable Long accountId) {
        accountService.softDeleteAccount(accountId, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.SOFT_DELETE_ACCOUNT_SUCCESS, null)
        );
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Account.HARD_DELETE)
    public ResponseEntity<ApiResponse<Void>> hardDeleteAccount(@PathVariable Long accountId) {
        accountService.hardDeleteAccount(accountId, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(
                ApiResponse.success(200, MessageKeys.Account.HARD_DELETE_ACCOUNT_SUCCESS, null)
        );
    }
}