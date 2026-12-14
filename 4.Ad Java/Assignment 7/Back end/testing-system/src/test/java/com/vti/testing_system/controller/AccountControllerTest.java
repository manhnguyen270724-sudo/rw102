package com.vti.testing_system.controller;

import com.vti.testing_system.dto.AccountDTO;
import com.vti.testing_system.exception.DuplicateResourceException;
import com.vti.testing_system.exception.GlobalExceptionHandler;
import com.vti.testing_system.exception.ResourceNotFoundException;
import com.vti.testing_system.form.CreatingAccountForm;
import com.vti.testing_system.form.UpdatingAccountForm;
import com.vti.testing_system.service.IAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private IAccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private MockMvc mockMvc;

    private AccountDTO sampleDTO;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        PageableHandlerMethodArgumentResolver pageableResolver = new PageableHandlerMethodArgumentResolver();
        pageableResolver.setOneIndexedParameters(true);
        pageableResolver.setFallbackPageable(PageRequest.of(0, 10));

        mockMvc = MockMvcBuilders.standaloneSetup(accountController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(pageableResolver)
                .setValidator(validator)
                .build();

        sampleDTO = new AccountDTO(
                1,
                "an@vti.com",
                "an.nguyen",
                "Nguyen Van An",
                1,
                "Sale",
                2,
                "DEV",
                LocalDateTime.of(2026, 12, 11, 10, 30, 0)
        );
    }

    @Test
    void findAll_returnsAccountDTOPage() throws Exception {
        Page<AccountDTO> page = new PageImpl<>(List.of(sampleDTO), PageRequest.of(0, 10), 1);
        when(accountService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/accounts")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].email").value("an@vti.com"))
                .andExpect(jsonPath("$.content[0].departmentName").value("Sale"))
                .andExpect(jsonPath("$.content[0].positionName").value("DEV"))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void findById_returns404WhenNotFound() throws Exception {
        when(accountService.findById(99))
                .thenThrow(new ResourceNotFoundException("Account ID không tồn tại!"));

        mockMvc.perform(get("/api/v1/accounts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account ID không tồn tại!"));
    }

    @Test
    void search_filtersByUserName() throws Exception {
        when(accountService.findByUserName("an")).thenReturn(List.of(sampleDTO));

        mockMvc.perform(get("/api/v1/accounts/search").param("userName", "an"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("an.nguyen"));
    }

    @Test
    void create_returnsCreatedDTO() throws Exception {
        when(accountService.create(any(CreatingAccountForm.class))).thenReturn(sampleDTO);

        String body = """
                {
                  "email": "an@vti.com",
                  "userName": "an.nguyen",
                  "fullName": "Nguyen Van An",
                  "departmentId": 1,
                  "positionId": 2
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userName").value("an.nguyen"));
    }

    @Test
    void create_returns400OnInvalidForm() throws Exception {
        String invalidBody = """
                {
                  "email": "not-an-email",
                  "userName": "",
                  "departmentId": 1,
                  "positionId": 2
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void create_returns400OnDuplicateResource() throws Exception {
        when(accountService.create(any(CreatingAccountForm.class)))
                .thenThrow(new DuplicateResourceException("Email đã tồn tại!"));

        String body = """
                {
                  "email": "an@vti.com",
                  "userName": "an.nguyen",
                  "fullName": "Nguyen Van An",
                  "departmentId": 1,
                  "positionId": 2
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email đã tồn tại!"));
    }

    @Test
    void update_returnsUpdatedDTO() throws Exception {
        when(accountService.update(eq(1), any(UpdatingAccountForm.class))).thenReturn(sampleDTO);

        String body = """
                {
                  "email": "an@vti.com",
                  "userName": "an.nguyen",
                  "fullName": "Nguyen Van An",
                  "departmentId": 1,
                  "positionId": 2
                }
                """;

        mockMvc.perform(put("/api/v1/accounts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returnsNoContentOr404() throws Exception {
        doNothing().when(accountService).deleteById(1);
        mockMvc.perform(delete("/api/v1/accounts/1"))
                .andExpect(status().isNoContent());

        doThrow(new ResourceNotFoundException("Account ID không tồn tại!"))
                .when(accountService).deleteById(99);
        mockMvc.perform(delete("/api/v1/accounts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account ID không tồn tại!"));
    }
}
