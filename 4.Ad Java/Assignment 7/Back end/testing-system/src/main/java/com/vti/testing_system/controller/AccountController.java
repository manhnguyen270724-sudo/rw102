package com.vti.testing_system.controller;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.form.CreatingAccountForm;
import com.vti.testing_system.form.UpdatingAccountForm;
import com.vti.testing_system.service.IAccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing CRUD and search endpoints for Account resources.
 */
@RestController
@CrossOrigin("*")
@RequestMapping("api/v1/accounts")
public class AccountController {

    @Autowired
    private IAccountService accountService;

    @GetMapping
    public Page<AccountDTO> findAll(Pageable pageable) {
        return accountService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public AccountDTO findById(@PathVariable Integer id) {
        return accountService.findById(id);
    }

    @GetMapping("/search")
    public List<AccountDTO> findByUserName(
            @RequestParam(name = "userName", required = false, defaultValue = "") String userName) {
        return accountService.findByUserName(userName);
    }

    @PostMapping
    public ResponseEntity<AccountDTO> create(@Valid @RequestBody CreatingAccountForm form) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(form));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdatingAccountForm form) {
        return ResponseEntity.ok(accountService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) {
        accountService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
