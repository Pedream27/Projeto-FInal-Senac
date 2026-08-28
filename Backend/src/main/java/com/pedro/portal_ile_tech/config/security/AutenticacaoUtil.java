package com.pedro.portal_ile_tech.config.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AutenticacaoUtil {

    private AutenticacaoUtil() {
    }

    public static Long usuarioLogadoId() {
        return usuarioLogado().getId();
    }

    public static UsuarioDetailsImpl usuarioLogado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null 
                || !authentication.isAuthenticated() 
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new RuntimeException("Acesso negado: nenhum usuário autenticado.");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UsuarioDetailsImpl usuarioDetails) {
            return usuarioDetails;
        }

        throw new IllegalStateException("O principal no SecurityContext não é uma instância de UsuarioDetailsImpl. Tipo encontrado: " + principal.getClass().getName());
    }
}