package com.example.dataware.todolist.filter.jwt.service;

import java.security.Key;
import java.time.Duration;
import java.util.Date;
// import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.example.dataware.todolist.entity.User;
import com.example.dataware.todolist.filter.jwt.JwtProperties;
import com.example.dataware.todolist.filter.jwt.enums.TokenType;
import com.example.dataware.todolist.filter.jwt.payload.JwtPayload;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class JwtService {
    private final SecretKey accessKey;
    private final Duration accessExp;
    private final SecretKey refreshKey;
    private final Duration refreshExp;

    public JwtService(
            @Qualifier("accessKey") SecretKey accessKey,
            @Qualifier("refreshKey") SecretKey refreshKey,
            JwtProperties jwtProperties) {
        this.accessKey = accessKey;
        this.accessExp = jwtProperties.getAccessExpiration();
        this.refreshKey = refreshKey;
        this.refreshExp = jwtProperties.getRefreshExpiration();
    }

    // --- Generazione token ---

    public String generateToken(User user, Key key, Duration exp) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + exp.toMillis()))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateAccessToken(User user) {
        return generateToken(user, accessKey, accessExp);
    }

    public String generateRefreshToken(User user) {
        return generateToken(user, refreshKey, refreshExp);
    }

    // --- Estrazione claim ---

    private Claims extractAllClaims(String token, TokenType tokenType) {
        Key key = tokenType == TokenType.REFRESH ? refreshKey : accessKey;
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Verifica il token una sola volta e ricava il principal dai claim validati.
     * Il ruolo viene utilizzato solo per gli access token.
     */
    public JwtPayload extractPayload(String token, TokenType tokenType) {
        Claims claims = extractAllClaims(token, tokenType);

        return JwtPayload.builder()
                .userId(claims.get("userId", Long.class))
                .email(claims.getSubject())
                .role(tokenType == TokenType.ACCESS ? claims.get("role", String.class) : null)
                .build();
    }

    /**
     * Questo metodo utilizza i Generics e le Lambda Expressions per estrarre
     * dinamicamente un claim dal token JWT.
     *
     * Il parametro `resolver` è una lambda che prende in input un oggetto
     * `Claims` e restituisce un valore di tipo `T`.
     *
     * Esempi di resolver:
     * - claims -> claims.getSubject() // restituisce l'email dell'utente
     * Function<Claims, T> resolver = claims -> claims.getSubject();
     * 
     * - claims -> claims.get("id", Long.class) // restituisce l'id utente
     * Function<Claims, T> resolver = claims -> claims.get("id", Long.class);
     *
     * Il metodo estrae i claims dal token e poi invoca la funzione passata
     * come argomento tramite `resolver.apply(claims)`.
     */

    // public <T> T extractClaim(String token, TokenType tokenType, Function<Claims,
    // T> resolver) {

    // // Estrazione di tutti i claims dal token
    // Claims claims = extractAllClaims(token, tokenType);

    // // Invocazione della funzione resolver per ottenere il claim desiderato
    // return resolver.apply(claims);
    // }

    // public String extractEmail(String token, TokenType tokenType) {
    // return extractClaim(token, tokenType, claims -> claims.getSubject());
    // }

    // public Long extractUserId(String token, TokenType tokenType) {
    // return extractClaim(token, tokenType, claims -> claims.get("id",
    // Long.class));
    // }

}
