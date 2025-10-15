package com.example.springauth.controller;

import com.example.springauth.dto.AuthDtos;
import com.example.springauth.service.AuthService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Validated AuthDtos.RegisterRequest req) {
        var r = authService.register(req);
        return ResponseEntity.ok(r);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Validated AuthDtos.LoginRequest req) {
        var r = authService.login(req);
        return ResponseEntity.ok(r);
    }

    @PostMapping("/token/refresh")
    public ResponseEntity<?> refresh(@RequestBody @Validated AuthDtos.RefreshRequest req) {
        var r = authService.refresh(req);
        return ResponseEntity.ok(r);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody AuthDtos.RefreshRequest req) {
        authService.logout(req.getRefreshToken());
        return ResponseEntity.ok(java.util.Collections.singletonMap("success", true));
    }

    // Device endpoints (stubs)
    @PostMapping("/device/bind")
    public ResponseEntity<?> bindDevice(@RequestBody java.util.Map<String, String> body) {
        return ResponseEntity.ok(java.util.Collections.singletonMap("deviceId", body.get("deviceId")));
    }

    @GetMapping("/device")
    public ResponseEntity<?> listDevices() {
        return ResponseEntity.ok(java.util.Collections.emptyList());
    }

    @DeleteMapping("/device/{id}")
    public ResponseEntity<?> deleteDevice(@PathVariable String id) {
        return ResponseEntity.ok(java.util.Collections.singletonMap("success", true));
    }
}
