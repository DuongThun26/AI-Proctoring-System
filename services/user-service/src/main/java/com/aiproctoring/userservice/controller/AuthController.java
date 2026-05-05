package com.aiproctoring.userservice.controller;

import com.aiproctoring.userservice.dto.LoginRequest;
import com.aiproctoring.userservice.dto.LoginResponse;
import com.aiproctoring.userservice.dto.RegisterRequest;
import com.aiproctoring.userservice.dto.RegisterResponse;
import com.aiproctoring.userservice.service.AuthUserService;
import com.aiproctoring.userservice.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthUserService authUserService;
    private final JwtService jwtService;

    public AuthController(AuthUserService authUserService,
                          JwtService jwtService) {
        this.authUserService = authUserService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        AuthUserService.UserAccount account = authUserService.authenticate(request.username(), request.password());
        if (account == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credentials"));
        }

        String token = jwtService.generateToken(request.username(), account.role());
        return ResponseEntity.ok(new LoginResponse(token, account.role()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        boolean created = authUserService.register(request.username(), request.password());
        if (!created) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username already exists"));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new RegisterResponse(request.username(), "INVIGILATOR", "Registered successfully"));
    }
}
