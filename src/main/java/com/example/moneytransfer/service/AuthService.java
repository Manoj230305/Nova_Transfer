package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.auth.AuthResponseDto;
import com.example.moneytransfer.dto.auth.LoginRequestDto;
import com.example.moneytransfer.entity.UserEntity;
import com.example.moneytransfer.repository.UserRepository;
import com.example.moneytransfer.security.CustomUserDetails;
import com.example.moneytransfer.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager, 
                       JwtTokenProvider jwtTokenProvider,
                       PasswordEncoder passwordEncoder,
                       UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public AuthResponseDto authenticate(LoginRequestDto loginRequest) {
        log.debug("[AUTH FLOW] Starting authentication for user: {}", loginRequest.getUsername());

        // 1. Fetch user from DB and log details
        Optional<UserEntity> userOpt = userRepository.findByUsername(loginRequest.getUsername());
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            log.debug("[AUTH FLOW] User fetched from DB: username={}, status={}, role={}", 
                      user.getUsername(), user.getStatus(), user.getRole());
            
            // 2. Perform direct password matching check and log result
            boolean matches = passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash());
            log.debug("[AUTH FLOW] Password match check (raw vs hash in DB): {}", matches);
        } else {
            log.debug("[AUTH FLOW] User not found in DB for username: {}", loginRequest.getUsername());
        }

        // 3. Authenticate via AuthenticationManager
        try {
            log.debug("[AUTH FLOW] Attempting AuthenticationManager.authenticate() for user: {}", loginRequest.getUsername());
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            log.debug("[AUTH FLOW] AuthenticationManager successfully authenticated user: {}", loginRequest.getUsername());

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtTokenProvider.generateToken(authentication);
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            return new AuthResponseDto(token, userDetails.getId(), userDetails.getUsername(), roles);
        } catch (Exception e) {
            log.error("[AUTH FLOW] AuthenticationManager failed for user: {}. Error: {}", loginRequest.getUsername(), e.getMessage());
            throw e;
        }
    }
}
