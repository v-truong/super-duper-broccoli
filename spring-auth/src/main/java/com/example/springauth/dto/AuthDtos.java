package com.example.springauth.dto;

import lombok.Data;

public class AuthDtos {
    @Data
    public static class LoginRequest { private String identity; private String password; }

    @Data
    public static class RegisterRequest { private String identity; private String password; private String profile; private String ekycToken; }

    @Data
    public static class TokenResponse { private String accessToken; private String refreshToken; private long expiresIn; }

    @Data
    public static class RefreshRequest { private String refreshToken; }
}
