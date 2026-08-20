package com.pedro.portal_ile_tech.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.pedro.portal_ile_tech.model.dtos.AuthResponse;
import com.pedro.portal_ile_tech.model.dtos.LoginRequest;
import com.pedro.portal_ile_tech.model.dtos.RegistroRequest;
import com.pedro.portal_ile_tech.services.AutenticacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints públicos responsáveis pelo cadastro de novos usuários e autenticação via JWT.")
public class AuthController {

    private final AutenticacaoService autenticacaoService;

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Cadastrar novo usuário",
        description = "Registra um novo usuário no sistema com base nos dados fornecidos e retorna o token JWT de acesso."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso", 
                     content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado", content = @Content)
    })
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest requisicao) {
        return autenticacaoService.registrar(requisicao);
    }

    @PostMapping("/login")
    @Operation(
        summary = "Fazer Login",
        description = "Autentica o usuário com base no e-mail e senha cadastrados, devolvendo um token JWT válido para requisições protegidas."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login realizado com sucesso", 
                     content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas (e-mail ou senha incorretos)", content = @Content)
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest requisicao) {
        return autenticacaoService.login(requisicao);
    }
}