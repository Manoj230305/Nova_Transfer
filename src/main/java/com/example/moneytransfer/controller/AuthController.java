package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.auth.AuthResponseDto;
import com.example.moneytransfer.dto.auth.LoginRequestDto;
import com.example.moneytransfer.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequest) {
        AuthResponseDto response = authService.authenticate(loginRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
