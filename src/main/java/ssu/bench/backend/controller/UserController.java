package ssu.bench.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ssu.bench.backend.dtos.UserProfileResponse;
import ssu.bench.backend.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> profile(Principal principal) {
        return ResponseEntity.ok().body(service.getProfile(principal.getName()));
    }
}
