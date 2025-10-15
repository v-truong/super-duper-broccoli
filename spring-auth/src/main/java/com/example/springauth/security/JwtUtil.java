package com.example.springauth.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;


import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${app.jwt.keystore.private-key}")
    private Resource privateKeyResource;

    @Value("${app.jwt.keystore.public-key}")
    private Resource publicKeyResource;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    @Value("${app.jwt.expiration-seconds:900}")
    private long expirationSeconds;

    private RSAPrivateKey privateKey;
    private RSAPublicKey publicKey;
    private Algorithm algorithm;

    @PostConstruct
    public void init() throws Exception {
        String pkPem = readResource(privateKeyResource);
        String pubPem = readResource(publicKeyResource);
        privateKey = (RSAPrivateKey) readPrivateKeyFromPem(pkPem);
        publicKey = (RSAPublicKey) readPublicKeyFromPem(pubPem);
        algorithm = Algorithm.RSA256(publicKey, privateKey);
    }

    private String readResource(Resource r) throws Exception {
        try (InputStream in = r.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private RSAPrivateKey readPrivateKeyFromPem(String pem) throws Exception {
        String s = pem.replaceAll("-----\\w+ PRIVATE KEY-----", "").replaceAll("\n", "");
        byte[] decoded = Base64.getDecoder().decode(s);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) kf.generatePrivate(spec);
    }

    private RSAPublicKey readPublicKeyFromPem(String pem) throws Exception {
        String s = pem.replaceAll("-----\\w+ PUBLIC KEY-----", "").replaceAll("\n", "");
        byte[] decoded = Base64.getDecoder().decode(s);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) kf.generatePublic(spec);
    }

    public String generateAccessToken(String sub, String[] roles) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationSeconds * 1000);
        return JWT.create()
                .withIssuer(issuer)
                .withAudience(audience)
                .withSubject(sub)
                .withArrayClaim("roles", roles)
                .withIssuedAt(now)
                .withExpiresAt(exp)
                .sign(algorithm);
    }

    public DecodedJWT verify(String token) {
        return JWT.require(algorithm).withIssuer(issuer).build().verify(token);
    }
}
