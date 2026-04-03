package ssu.bench.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ssu.bench.backend.dtos.AuthenticationResponse;
import ssu.bench.backend.dtos.UserLoginRequest;
import ssu.bench.backend.dtos.UserRegisterRequest;
import ssu.bench.backend.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody @Valid UserRegisterRequest request,
                                                           HttpServletResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerUser(request, response));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid UserLoginRequest request,
                                                        HttpServletResponse response) {
        return ResponseEntity.ok().body(service.authenticateUser(request, response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(HttpServletRequest request,
                                                 HttpServletResponse response) {
        return ResponseEntity.ok().body(service.refreshTokens(request, response));
    }
}
