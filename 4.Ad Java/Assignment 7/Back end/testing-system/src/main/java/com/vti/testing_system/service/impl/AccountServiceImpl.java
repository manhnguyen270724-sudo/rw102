package com.vti.testing_system.service.impl;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.entity.Department;
import com.vti.testing_system.entity.Position;
import com.vti.testing_system.exception.DuplicateResourceException;
import com.vti.testing_system.exception.ResourceNotFoundException;
import com.vti.testing_system.form.AccountForm;
import com.vti.testing_system.form.CreatingAccountForm;
import com.vti.testing_system.form.UpdatingAccountForm;
import com.vti.testing_system.repository.IAccountRepository;
import com.vti.testing_system.repository.IDepartmentRepository;
import com.vti.testing_system.repository.IPositionRepository;
import com.vti.testing_system.service.IAccountService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of {@link IAccountService} handling validation, mapping, and persistence.
 */
@Service
public class AccountServiceImpl implements IAccountService {

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IDepartmentRepository departmentRepository;

    @Autowired
    private IPositionRepository positionRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Page<AccountDTO> findAll(Pageable pageable) {
        return accountRepository.findAll(pageable)
                .map(acc -> modelMapper.map(acc, AccountDTO.class));
    }

    @Override
    public AccountDTO findById(Integer id) {
        return modelMapper.map(findEntityById(id), AccountDTO.class);
    }

    @Override
    public List<AccountDTO> findByUserName(String userName) {
        if (userName == null || userName.isBlank()) {
            return toDTOList(accountRepository.findAll());
        }
        return toDTOList(accountRepository.findByUserNameContainsIgnoreCase(userName.trim()));
    }

    @Override
    public AccountDTO create(CreatingAccountForm form) {
        return saveFromForm(new Account(), form, null);
    }

    @Override
    public AccountDTO update(Integer id, UpdatingAccountForm form) {
        Account existingAccount = findEntityById(id);
        return saveFromForm(existingAccount, form, existingAccount);
    }

    @Override
    public void deleteById(Integer id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account ID không tồn tại!");
        }
        accountRepository.deleteById(id);
    }

    private AccountDTO saveFromForm(Account target, AccountForm form, Account existingAccount) {
        validateRequired(form);
        String email = form.getEmail().trim();
        String userName = form.getUserName().trim();

        validateUniqueness(email, userName, existingAccount);

        target.setEmail(email);
        target.setUserName(userName);
        target.setFullName(form.getFullName() == null || form.getFullName().isBlank()
                ? "NO NAME" : form.getFullName().trim());
        target.setDepartment(findDepartment(form.getDepartmentId()));
        target.setPosition(findPosition(form.getPositionId()));

        return modelMapper.map(accountRepository.save(target), AccountDTO.class);
    }

    private void validateUniqueness(String email, String userName, Account existingAccount) {
        boolean emailChanged = existingAccount == null
                || !existingAccount.getEmail().equalsIgnoreCase(email);
        if (emailChanged && accountRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email đã tồn tại!");
        }

        boolean userNameChanged = existingAccount == null
                || !existingAccount.getUserName().equalsIgnoreCase(userName);
        if (userNameChanged && accountRepository.existsByUserName(userName)) {
            throw new DuplicateResourceException("User name đã tồn tại!");
        }
    }

    private void validateRequired(AccountForm form) {
        if (form == null || form.getEmail() == null || form.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email không được để trống!");
        }
        if (form.getUserName() == null || form.getUserName().isBlank()) {
            throw new IllegalArgumentException("User name không được để trống!");
        }
        if (form.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department không được để trống!");
        }
        if (form.getPositionId() == null) {
            throw new IllegalArgumentException("Position không được để trống!");
        }
    }

    private Account findEntityById(Integer id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account ID không tồn tại!"));
    }

    private Department findDepartment(Integer departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department ID không tồn tại!"));
    }

    private Position findPosition(Integer positionId) {
        return positionRepository.findById(positionId)
                .orElseThrow(() -> new ResourceNotFoundException("Position ID không tồn tại!"));
    }

    private List<AccountDTO> toDTOList(List<Account> accounts) {
        return accounts.stream()
                .map(acc -> modelMapper.map(acc, AccountDTO.class))
                .toList();
    }
}
