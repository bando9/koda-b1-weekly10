package com.koda.kodadesk.auth.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.koda.kodadesk.auth.dtos.LoginRequest;
import com.koda.kodadesk.auth.dtos.RegisterRequest;
import com.koda.kodadesk.auth.dtos.TokenResponse;
import com.koda.kodadesk.auth.dtos.UserResponse;
import com.koda.kodadesk.auth.security.KodaDeskPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final AccountService accountService;
    private final AuthenticationManager manager;
    private final TokenService tokenService;

    public UserResponse register(RegisterRequest request) {
        String hash = passwordEncoder.encode(request.password());
        return accountService.createRequester(request, hash);
    }

    public TokenResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken attempt = UsernamePasswordAuthenticationToken
                .unauthenticated(request.email(), request.password());
        Authentication result = manager.authenticate(attempt);
        KodaDeskPrincipal principal = (KodaDeskPrincipal) result.getPrincipal();
        return tokenService.issue(principal);
    }
}
