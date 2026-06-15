package com.example.demo.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {
    
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration}")
    private long expiration;
    
    public String generateJwt(Map<String, String> u1, String role) {
        SecretKey skey = Keys.hmacShaKeyFor(secretKey.getBytes());
        Map<String, String> claim = new HashMap<>();
        claim.put("un", u1.get("username"));
        claim.put("role", role);
        claim.put("id", u1.get("id"));  // Added user ID for Node.js
        return Jwts.builder()
                .claims(claim)
                .issuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + expiration))
                .signWith(skey)
                .compact();
    }
    
    public Map<String, String> validateJWT(String token) throws Exception {
        SecretKey skey = Keys.hmacShaKeyFor(secretKey.getBytes());
        Map<String, String> pjwt = new HashMap<>();
        Claims claim = Jwts.parser()
                .verifyWith(skey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        if (claim == null || claim.getExpiration().before(new Date())) {
            throw new Exception("Token invalid");
        }
        pjwt.put("username", claim.get("un").toString());
        pjwt.put("role", claim.get("role").toString());
        pjwt.put("id", claim.get("id").toString());  // Added user ID extraction
        return pjwt;
    }
}