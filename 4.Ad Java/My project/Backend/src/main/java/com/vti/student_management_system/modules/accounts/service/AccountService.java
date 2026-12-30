package com.vti.student_management_system.modules.accounts.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.modules.accounts.dto.AccountDtos.*;
import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.entity.AccountStatus;
import com.vti.student_management_system.modules.accounts.entity.Role;
import com.vti.student_management_system.modules.accounts.repository.AccountRepository;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<AccountResponse> search(String keyword, Role role, Pageable pageable) {
        return accountRepository.search(keyword, role, pageable).map(this::toDto);
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest req) {
        String username = req.username().trim();
        String email = req.email().trim();

        if (accountRepository.existsByUsername(username)) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại: " + username);
        }
        if (accountRepository.existsByEmail(email)) {
            throw new BadRequestException("Email đã tồn tại: " + email);
        }

        Account account = Account.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(req.role())
                .status(AccountStatus.ACTIVE)
                .build();

        return toDto(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse updateRole(Integer id, Role role) {
        Account account = findById(id);
        account.setRole(role);
        return toDto(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse updateStatus(Integer id, AccountStatus status, Integer currentAccountId) {
        if (id.equals(currentAccountId) && status == AccountStatus.LOCKED) {
            throw new BadRequestException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        Account account = findById(id);
        account.setStatus(status);
        return toDto(accountRepository.save(account));
    }

    @Transactional
    public Map<String, Object> resetPassword(Integer id, String newPassword) {
        Account account = findById(id);
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        accountRepository.save(account);
        return Map.of("message", "Đã đặt lại mật khẩu cho tài khoản " + account.getUsername());
    }

    @Transactional
    public void delete(Integer id, Integer currentAccountId) {
        if (id.equals(currentAccountId)) {
            throw new BadRequestException("Không thể tự xóa tài khoản đang đăng nhập.");
        }
        Account account = findById(id);
        if (studentRepository.findByAccountAccountId(id).isPresent()) {
            throw new BadRequestException("Tài khoản này đang liên kết với hồ sơ sinh viên. Hãy xóa hồ sơ sinh viên trước.");
        }
        accountRepository.delete(account);
    }

    private Account findById(Integer id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với ID: " + id));
    }

    private AccountResponse toDto(Account a) {
        return new AccountResponse(a.getAccountId(), a.getUsername(), a.getEmail(), a.getRole(), a.getStatus());
    }
}
