package com.vti.testing_system.repository;

import com.vti.testing_system.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.department ORDER BY a.id ASC")
    List<Account> findAllWithDepartment();

    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.department WHERE a.id = :id")
    Optional<Account> findByIdWithDepartment(@Param("id") Integer id);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmailAndIdNot(String email, Integer id);

    boolean existsByUsernameAndIdNot(String username, Integer id);

    @Modifying
    @Query(value = "DELETE FROM group_account WHERE account_id = :accountId", nativeQuery = true)
    void deleteGroupAccountLinks(@Param("accountId") Integer accountId);

    @Modifying
    @Query(value = "UPDATE `groups` SET creator_id = NULL WHERE creator_id = :accountId", nativeQuery = true)
    void clearGroupCreator(@Param("accountId") Integer accountId);
}
