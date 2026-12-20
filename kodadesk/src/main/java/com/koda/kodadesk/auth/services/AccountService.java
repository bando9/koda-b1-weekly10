package com.koda.kodadesk.auth.services;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.dtos.RegisterRequest;
import com.koda.kodadesk.auth.dtos.UserResponse;
import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.Role;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.RoleRepository;
import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.auth.security.KodaDeskPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final UserRepository users;
    private final RoleRepository roles;

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private String normalizeText(String value) {
        return value == null ? null : value.strip();
    }

    @Transactional
    public UserResponse createRequester(RegisterRequest request, String passwordHash) {
        String email = normalizeEmail(request.email());
        String username = normalizeText(request.username());
        String employeeNumber = normalizeText(request.employeeNumber()).toUpperCase(Locale.ROOT);

        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email " + request.email() + " is already registered");
        }

        if (users.existsByUsernameIgnoreCase(request.username())) {
            throw new IllegalArgumentException("Username " + request.email() + " is already registered");
        }

        if (users.existsByEmployeeNumberIgnoreCase(employeeNumber)) {
            throw new IllegalArgumentException("Employee number " + request.email() + " is already registered");
        }

        Role requesterRole = roles.findByCode(RoleCode.REQUESTER)
                .orElseThrow(() -> new IllegalStateException("REQUESTER role is not available in database"));

        User account = new User(
                username,
                employeeNumber,
                normalizeText(request.fullName()),
                email,
                normalizeText(request.phone()),
                passwordHash,
                requesterRole);

        User saved = users.saveAndFlush(account);
        return UserResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User account = users.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("invalid credentials"));
        return new KodaDeskPrincipal(account);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findActive(long id) {
        return users.findByIdAndIsActiveTrue(id).map(UserResponse::from);
    }

}
