package com.example.springauth.service;

import com.example.springauth.dto.AuthDtos;
import com.example.springauth.model.RefreshToken;
import com.example.springauth.model.Role;
import com.example.springauth.model.User;
import com.example.springauth.repository.RefreshTokenRepository;
import com.example.springauth.repository.UserRepository;
import com.example.springauth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${app.jwt.refresh-token-ttl-seconds:604800}")
    private long refreshTokenTtl;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtUtil = jwtUtil;
    }

    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest req) {
        if (userRepository.findByIdentity(req.getIdentity()).isPresent()) throw new RuntimeException("identity exists");
        User u = new User();
        u.setIdentity(req.getIdentity());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setProfileJson(req.getProfile());
        u.setRoles(new HashSet<>());
        u.getRoles().add(Role.USER);
        userRepository.save(u);
        AuthDtos.TokenResponse tr = createTokensForUser(u);
        return tr;
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req) {
        Optional<User> uo = userRepository.findByIdentity(req.getIdentity());
        if (uo.isEmpty()) throw new RuntimeException("invalid credentials");
        User u = uo.get();
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) throw new RuntimeException("invalid credentials");
        return createTokensForUser(u);
    }

    private AuthDtos.TokenResponse createTokensForUser(User u) {
        String[] roles = u.getRoles().stream().map(Enum::name).toArray(String[]::new);
        String access = jwtUtil.generateAccessToken(u.getId().toString(), roles);
        String refreshToken = java.util.UUID.randomUUID().toString();
        RefreshToken rt = new RefreshToken();
        rt.setToken(refreshToken);
        rt.setUser(u);
        rt.setExpiresAt(Instant.now().plusSeconds(refreshTokenTtl));
        refreshTokenRepository.save(rt);
        AuthDtos.TokenResponse tr = new AuthDtos.TokenResponse();
        tr.setAccessToken(access);
        tr.setRefreshToken(refreshToken);
        tr.setExpiresIn(jwtUtil.verify(access).getExpiresAt().getTime() / 1000);
        return tr;
    }

    public AuthDtos.TokenResponse refresh(AuthDtos.RefreshRequest req) {
        RefreshToken rt = refreshTokenRepository.findByToken(req.getRefreshToken()).orElseThrow(() -> new RuntimeException("invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) throw new RuntimeException("invalid refresh token");
        // rotate
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
        return createTokensForUser(rt.getUser());
    }

    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> { rt.setRevoked(true); refreshTokenRepository.save(rt); });
    }
}
