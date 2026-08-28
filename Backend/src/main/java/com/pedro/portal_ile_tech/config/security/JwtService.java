package com.pedro.portal_ile_tech.config.security;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String segredo;

    @Value("${app.jwt.expiration-ms}")
    private long expiracaoMs;

    private SecretKey chave() {
        return Keys.hmacShaKeyFor(segredo.getBytes());
    }

    public String gerarToken(UsuarioDetailsImpl usuario) {
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("usuarioId", usuario.getId())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiracaoMs))
                .signWith(chave())
                .compact();
    }

    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    public Long extrairUsuarioId(String token) {
        Claims claims = extrairTodasClaims(token);
        return claims.get("usuarioId", Long.class);
    }

    public boolean tokenValido(String token, UsuarioDetailsImpl usuario) {
        String email = extrairEmail(token);
        return email.equals(usuario.getUsername()) && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return extrairClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extrairClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extrairTodasClaims(token));
    }

    private Claims extrairTodasClaims(String token) {
        return Jwts.parser()
                .verifyWith(chave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}