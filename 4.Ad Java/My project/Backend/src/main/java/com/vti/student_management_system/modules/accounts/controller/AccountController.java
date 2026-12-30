package com.vti.student_management_system.modules.accounts.controller;

import com.vti.student_management_system.common.security.CustomUserDetails;
import com.vti.student_management_system.modules.accounts.dto.AccountDtos.*;
import com.vti.student_management_system.modules.accounts.entity.Role;
import com.vti.student_management_system.modules.accounts.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public Page<AccountResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Role role,
            @PageableDefault(size = 10, sort = "accountId", direction = Sort.Direction.DESC) Pageable pageable) {
        return accountService.search(keyword, role, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
        return accountService.create(request);
    }

    @PutMapping("/{id}/role")
    public AccountResponse updateRole(@PathVariable Integer id, @Valid @RequestBody UpdateRoleRequest request) {
        return accountService.updateRole(id, request.role());
    }

    @PutMapping("/{id}/status")
    public AccountResponse updateStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return accountService.updateStatus(id, request.status(), currentUser.getAccountId());
    }

    @PostMapping("/{id}/reset-password")
    public Map<String, Object> resetPassword(
            @PathVariable Integer id,
            @Valid @RequestBody AdminResetPasswordRequest request) {
        return accountService.resetPassword(id, request.newPassword());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id, @AuthenticationPrincipal CustomUserDetails currentUser) {
        accountService.delete(id, currentUser.getAccountId());
    }
}
