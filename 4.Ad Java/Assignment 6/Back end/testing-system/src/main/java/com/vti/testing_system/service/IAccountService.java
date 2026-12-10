package com.vti.testing_system.service;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.form.CreatingAccountForm;
import com.vti.testing_system.form.UpdatingAccountForm;

import java.util.List;

/**
 * Service contract for Account CRUD and search operations using DTOs and Forms.
 */
public interface IAccountService {
    List<AccountDTO> findAll();

    AccountDTO findById(Integer id);

    List<AccountDTO> findByUserName(String userName);

    AccountDTO create(CreatingAccountForm form);

    AccountDTO update(Integer id, UpdatingAccountForm form);

    void deleteById(Integer id);
}
