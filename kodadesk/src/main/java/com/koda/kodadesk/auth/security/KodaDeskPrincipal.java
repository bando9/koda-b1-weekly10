package com.koda.kodadesk.auth.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.koda.kodadesk.auth.models.User;

import lombok.Getter;

@Getter
public class KodaDeskPrincipal extends org.springframework.security.core.userdetails.User {
    private final Long userId;
    private final String fullName;
    private final String employeeNumber;
    private final List<String> roleCodes;

    public KodaDeskPrincipal(User user) {
        super(user.getUsername(), user.getPasswordHash(), user.getIsActive(), true, true, true,
                user.roleCodes().stream().map(code -> new SimpleGrantedAuthority("ROLE_" + code)).toList());

        this.userId = user.getId();
        this.fullName = user.getFullName();
        this.employeeNumber = user.getEmployeeNumber();
        this.roleCodes = user.roleCodes();
    }

}
