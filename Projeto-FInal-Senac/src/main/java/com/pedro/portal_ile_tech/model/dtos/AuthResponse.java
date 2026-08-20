package com.pedro.portal_ile_tech.model.dtos;


public record AuthResponse(
        String token,
        Long usuarioId,
        String nome,
        String email,
        String papel
) {
}