package com.vti.testing_system.service;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.dto.AccountRequest;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.entity.Department;
import com.vti.testing_system.exception.DuplicateResourceException;
import com.vti.testing_system.exception.ResourceNotFoundException;
import com.vti.testing_system.repository.AccountRepository;
import com.vti.testing_system.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAllWithDepartment().stream()
                .map(AccountDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountById(Integer id) {
        Account account = accountRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return AccountDTO.fromEntity(account);
    }

    @Transactional
    public AccountDTO createAccount(AccountRequest request) {
        String email = request.getEmail().trim();
        String username = request.getUsername().trim();
        String fullName = request.getFullName().trim();

        if (accountRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        if (accountRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }

        Account account = new Account();
        account.setEmail(email);
        account.setUsername(username);
        account.setFullName(fullName);
        account.setDepartment(resolveDepartment(request.getDepartmentId()));

        Account saved = accountRepository.save(account);
        return AccountDTO.fromEntity(saved);
    }

    @Transactional
    public AccountDTO updateAccount(Integer id, AccountRequest request) {
        Account account = accountRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        String email = request.getEmail().trim();
        String username = request.getUsername().trim();
        String fullName = request.getFullName().trim();

        if (accountRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        if (accountRepository.existsByUsernameAndIdNot(username, id)) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }

        account.setEmail(email);
        account.setUsername(username);
        account.setFullName(fullName);
        account.setDepartment(resolveDepartment(request.getDepartmentId()));

        Account updated = accountRepository.save(account);
        return AccountDTO.fromEntity(updated);
    }

    @Transactional
    public void deleteAccount(Integer id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account not found with id: " + id);
        }
        // Unlink foreign key references before deleting the account
        accountRepository.deleteGroupAccountLinks(id);
        accountRepository.clearGroupCreator(id);
        accountRepository.deleteById(id);
    }

    private Department resolveDepartment(Integer departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + departmentId));
    }
}
