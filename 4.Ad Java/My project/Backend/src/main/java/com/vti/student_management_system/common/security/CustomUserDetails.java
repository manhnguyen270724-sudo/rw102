package com.vti.student_management_system.common.security;

import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.entity.AccountStatus;
import com.vti.student_management_system.modules.accounts.entity.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Integer accountId;
    private final String username;
    private final String email;
    private final String password;
    private final Role role;
    private final AccountStatus status;

    public CustomUserDetails(Account account) {
        this.accountId = account.getAccountId();
        this.username = account.getUsername();
        this.email = account.getEmail();
        this.password = account.getPasswordHash();
        this.role = account.getRole();
        this.status = account.getStatus();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public boolean isAccountNonLocked() {
        return status == AccountStatus.ACTIVE;
    }

    @Override
    public boolean isEnabled() {
        return status == AccountStatus.ACTIVE;
    }
}
