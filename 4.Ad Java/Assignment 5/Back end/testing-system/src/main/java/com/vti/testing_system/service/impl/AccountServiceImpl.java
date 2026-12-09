package com.vti.testing_system.service.impl;

import com.vti.testing_system.dto.AccountRequest;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.entity.Department;
import com.vti.testing_system.entity.Position;
import com.vti.testing_system.repository.IAccountRepository;
import com.vti.testing_system.repository.IDepartmentRepository;
import com.vti.testing_system.repository.IPositionRepository;
import com.vti.testing_system.service.IAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountServiceImpl implements IAccountService {

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IDepartmentRepository departmentRepository;

    @Autowired
    private IPositionRepository positionRepository;

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Override
    public Account findById(Integer id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account ID không tồn tại!"));
    }

    @Override
    public List<Account> findByUserName(String userName) {
        return accountRepository.findByUserNameContains(userName);
    }

    @Override
    public Account create(AccountRequest request) {
        validateRequired(request);
        String email = request.getEmail().trim();
        String userName = request.getUserName().trim();

        if (accountRepository.existsByEmail(email)) {
            throw new RuntimeException("Email đã tồn tại!");
        }
        if (accountRepository.existsByUserName(userName)) {
            throw new RuntimeException("User name đã tồn tại!");
        }

        Department department = findDepartment(request.getDepartmentId());
        Position position = findPosition(request.getPositionId());
        Account account = new Account();
        account.setEmail(email);
        account.setUserName(userName);
        account.setFullName(request.getFullName() == null || request.getFullName().isBlank()
                ? "NO NAME" : request.getFullName().trim());
        account.setDepartment(department);
        account.setPosition(position);
        return accountRepository.save(account);
    }

    @Override
    public Account update(Integer id, AccountRequest request) {
        validateRequired(request);
        Account account = findById(id);
        String email = request.getEmail().trim();
        String userName = request.getUserName().trim();

        if (!account.getEmail().equals(email)
                && accountRepository.existsByEmail(email)) {
            throw new RuntimeException("Email đã tồn tại!");
        }
        if (!account.getUserName().equals(userName)
                && accountRepository.existsByUserName(userName)) {
            throw new RuntimeException("User name đã tồn tại!");
        }

        account.setEmail(email);
        account.setUserName(userName);
        account.setFullName(request.getFullName() == null || request.getFullName().isBlank()
                ? "NO NAME" : request.getFullName().trim());
        account.setDepartment(findDepartment(request.getDepartmentId()));
        account.setPosition(findPosition(request.getPositionId()));
        return accountRepository.save(account);
    }

    @Override
    public void deleteById(Integer id) {
        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("Account ID không tồn tại!");
        }
        accountRepository.deleteById(id);
    }

    private void validateRequired(AccountRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new RuntimeException("Email không được để trống!");
        }
        if (request.getUserName() == null || request.getUserName().isBlank()) {
            throw new RuntimeException("User name không được để trống!");
        }
        if (request.getDepartmentId() == null) {
            throw new RuntimeException("Department không được để trống!");
        }
        if (request.getPositionId() == null) {
            throw new RuntimeException("Position không được để trống!");
        }
    }

    private Department findDepartment(Integer departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department ID không tồn tại!"));
    }

    private Position findPosition(Integer positionId) {
        return positionRepository.findById(positionId)
                .orElseThrow(() -> new RuntimeException("Position ID không tồn tại!"));
    }
}
