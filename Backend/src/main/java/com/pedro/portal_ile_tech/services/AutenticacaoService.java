package com.pedro.portal_ile_tech.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.pedro.portal_ile_tech.config.security.JwtService;
import com.pedro.portal_ile_tech.config.security.UsuarioDetailsImpl;
import com.pedro.portal_ile_tech.model.dtos.AuthResponse;
import com.pedro.portal_ile_tech.model.dtos.LoginRequest;
import com.pedro.portal_ile_tech.model.dtos.RegistroRequest;
import com.pedro.portal_ile_tech.model.entities.Usuario;
import com.pedro.portal_ile_tech.repositories.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registrar(RegistroRequest requisicao) {
        if (usuarioRepository.existsByEmail(requisicao.email())) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }

        Usuario usuario = Usuario.builder()
                .nome(requisicao.nome())
                .email(requisicao.email())
                .senhaHash(passwordEncoder.encode(requisicao.senha()))
                .build();

        usuario = usuarioRepository.save(usuario);
        return gerarResposta(usuario);
    }

    public AuthResponse login(LoginRequest requisicao) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requisicao.email(), requisicao.senha()));
        } catch (Exception ex) {
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        Usuario usuario = usuarioRepository.findByEmail(requisicao.email())
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos."));

        return gerarResposta(usuario);
    }

    private AuthResponse gerarResposta(Usuario usuario) {
        UsuarioDetailsImpl detalhes = new UsuarioDetailsImpl(usuario);
        String token = jwtService.gerarToken(detalhes);
        return new AuthResponse(token, usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPapel().name());
    }
}
