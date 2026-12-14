package com.vti.testing_system.service.impl;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.entity.Department;
import com.vti.testing_system.entity.Position;
import com.vti.testing_system.enums.PositionName;
import com.vti.testing_system.exception.DuplicateResourceException;
import com.vti.testing_system.exception.ResourceNotFoundException;
import com.vti.testing_system.form.CreatingAccountForm;
import com.vti.testing_system.form.UpdatingAccountForm;
import com.vti.testing_system.repository.IAccountRepository;
import com.vti.testing_system.repository.IDepartmentRepository;
import com.vti.testing_system.repository.IPositionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private IAccountRepository accountRepository;

    @Mock
    private IDepartmentRepository departmentRepository;

    @Mock
    private IPositionRepository positionRepository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private AccountServiceImpl accountService;

    private Department department;
    private Position position;
    private Account sampleAccount;

    @BeforeEach
    void setUp() {
        department = new Department(1, "Sale");
        position = new Position(2, PositionName.DEV);
        sampleAccount = new Account(
                10,
                "an@vti.com",
                "an.nguyen",
                "Nguyen Van An",
                department,
                position,
                LocalDateTime.of(2026, 12, 11, 10, 0, 0)
        );
    }

    @Test
    void findAll_mapsEntitiesToDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        when(accountRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(sampleAccount), pageable, 1));

        Page<AccountDTO> result = accountService.findAll(pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalPages());
        AccountDTO dto = result.getContent().get(0);
        assertEquals(10, dto.getId());
        assertEquals("an@vti.com", dto.getEmail());
        assertEquals("an.nguyen", dto.getUserName());
        assertEquals("Nguyen Van An", dto.getFullName());
        assertEquals(1, dto.getDepartmentId());
        assertEquals("Sale", dto.getDepartmentName());
        assertEquals(2, dto.getPositionId());
        assertEquals("DEV", dto.getPositionName());
    }

    @Test
    void findById_throwsWhenMissing() {
        when(accountRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> accountService.findById(99));
    }

    @Test
    void findByUserName_returnsAllWhenBlank() {
        when(accountRepository.findAll()).thenReturn(List.of(sampleAccount));

        List<AccountDTO> result = accountService.findByUserName("   ");

        assertEquals(1, result.size());
        verify(accountRepository).findAll();
    }

    @Test
    void findByUserName_queriesRepositoryWhenProvided() {
        when(accountRepository.findByUserNameContainsIgnoreCase("an")).thenReturn(List.of(sampleAccount));

        List<AccountDTO> result = accountService.findByUserName(" an ");

        assertEquals(1, result.size());
        verify(accountRepository).findByUserNameContainsIgnoreCase("an");
    }

    @Test
    void create_trimsFieldsAndDefaultsFullName() {
        CreatingAccountForm form = new CreatingAccountForm();
        form.setEmail("  new@vti.com ");
        form.setUserName(" new.user ");
        form.setFullName("   ");
        form.setDepartmentId(1);
        form.setPositionId(2);

        when(accountRepository.existsByEmail("new@vti.com")).thenReturn(false);
        when(accountRepository.existsByUserName("new.user")).thenReturn(false);
        when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
        when(positionRepository.findById(2)).thenReturn(Optional.of(position));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            saved.setId(20);
            return saved;
        });

        AccountDTO created = accountService.create(form);

        assertEquals(20, created.getId());
        assertEquals("new@vti.com", created.getEmail());
        assertEquals("new.user", created.getUserName());
        assertEquals("NO NAME", created.getFullName());
        assertEquals("Sale", created.getDepartmentName());
        assertEquals("DEV", created.getPositionName());
    }

    @Test
    void create_throwsOnDuplicateEmail() {
        CreatingAccountForm form = new CreatingAccountForm();
        form.setEmail("an@vti.com");
        form.setUserName("other");
        form.setDepartmentId(1);
        form.setPositionId(2);

        when(accountRepository.existsByEmail("an@vti.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> accountService.create(form));
    }

    @Test
    void update_allowsSameEmailAndUpdatesFields() {
        UpdatingAccountForm form = new UpdatingAccountForm();
        form.setEmail("an@vti.com");
        form.setUserName("an.updated");
        form.setFullName("An Updated");
        form.setDepartmentId(1);
        form.setPositionId(2);

        when(accountRepository.findById(10)).thenReturn(Optional.of(sampleAccount));
        when(accountRepository.existsByUserName("an.updated")).thenReturn(false);
        when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
        when(positionRepository.findById(2)).thenReturn(Optional.of(position));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDTO updated = accountService.update(10, form);

        assertEquals("an.updated", updated.getUserName());
        assertEquals("An Updated", updated.getFullName());
    }

    @Test
    void deleteById_throwsWhenMissing() {
        when(accountRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> accountService.deleteById(99));
    }
}
