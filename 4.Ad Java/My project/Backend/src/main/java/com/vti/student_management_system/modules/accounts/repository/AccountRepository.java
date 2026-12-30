package com.vti.student_management_system.modules.accounts.repository;

import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    @Query("SELECT a FROM Account a WHERE a.username = :identifier OR a.email = :identifier")
    Optional<Account> findByUsernameOrEmail(@Param("identifier") String identifier);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
            SELECT a FROM Account a
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(a.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(a.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:role IS NULL OR a.role = :role)
            """)
    Page<Account> search(@Param("keyword") String keyword,
                         @Param("role") Role role,
                         Pageable pageable);
}
