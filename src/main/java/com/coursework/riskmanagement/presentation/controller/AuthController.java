package com.coursework.riskmanagement.presentation.controller;

import com.coursework.riskmanagement.application.dto.request.LoginRequest;
import com.coursework.riskmanagement.application.dto.request.RegisterRequest;
import com.coursework.riskmanagement.application.dto.response.AuthResponse;
import com.coursework.riskmanagement.application.usecase.auth.LoginUserUseCase;
import com.coursework.riskmanagement.application.usecase.auth.RegisterUserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = registerUserUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = loginUserUseCase.execute(request);
        return ResponseEntity.ok(response);
    }
}
