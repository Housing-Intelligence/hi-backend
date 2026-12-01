package com.meiocode.hihousing.auth.service;

import com.meiocode.hihousing.auth.dto.LoginRequest;
import com.meiocode.hihousing.auth.dto.LoginResponse;
import com.meiocode.hihousing.security.jwt.JwtService;
import com.meiocode.hihousing.user.security.AppUserPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        Authentication authentication;

        try {
            // Verify email and password
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.password()
                    )
            );

        } catch (AuthenticationException ex) {

            // Do not reveal whether email or password was incorrect
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Get authenticated user
        AppUserPrincipal principal =
                (AppUserPrincipal) authentication.getPrincipal();

        // Generate JWT
        String token = jwtService.generateToken(principal);

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                principal.getUserId(),
                principal.getUsername()
        );
    }
}
