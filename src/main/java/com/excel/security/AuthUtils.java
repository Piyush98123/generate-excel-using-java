package com.excel.security;


import com.excel.AuthProviderType;
import com.excel.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class AuthUtils {


    @Value("${jwt.secret.key}")
    private String jwtSecretKey;

    private SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String getAccessToken(User user){
        return Jwts.builder().subject(user.getUsername())
                .claim("userId",user.getId().toString())
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+1000*60*10)).
                signWith(getSecretKey()).compact();
    }


    public String getUserNameFromToken(String token) {
        Claims claims = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }

    public AuthProviderType getProviderType(String registrationId){
        return switch (registrationId.toLowerCase()){
            case "github" -> AuthProviderType.GITHUB;
            case "facebook" -> AuthProviderType.FACEBOOK;
            case "google" -> AuthProviderType.GOOGLE;
            default -> throw new IllegalArgumentException("Unsupported oauth2 provider");
        };
    }

    public String getProviderIdFromOauth2User(OAuth2User user, String registrationId){
        return switch (registrationId.toLowerCase()){
            case "google"->user.getAttribute("sub");
            case "github"-> user.getAttribute("id");
            default -> throw new IllegalArgumentException("Unsupported oauth2 provider");
        };
    }

    public String getUserNameFromOauth2User(OAuth2User auth2User, String registrationId, String providerId){
        String email = auth2User.getAttribute("email");
        if(email != null && !email.isBlank()) return email;
        return switch (registrationId.toLowerCase()){
            case "google"->auth2User.getAttribute("sub");
            case "github"-> auth2User.getAttribute("login");
            default -> providerId;
        };
    }
}
