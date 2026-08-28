package com.pedro.portal_ile_tech.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.config.security.AutenticacaoUtil;
import com.pedro.portal_ile_tech.model.entities.Usuario;
import com.pedro.portal_ile_tech.services.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Gerenciamento de perfis de usuários, dados cadastrais, fotos de perfil e rotas administrativas.")
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Listagem completa de usuários é ação administrativa
    @GetMapping
    @PreAuthorize("hasRole('MODERADOR')")
    @Operation(
        summary = "Listar todos os usuários (Apenas Moderador)",
        description = "Retorna uma lista completa contendo todos os usuários cadastrados na plataforma. Requer perfil de moderador.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de usuários retornada com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Requer papel de MODERADOR", content = @Content)
    })
    public List<Usuario> listar() {
        return usuarioService.listarTodos();
    }

    @GetMapping("/me")
    @Operation(
        summary = "Buscar dados do usuário logado",
        description = "Retorna os detalhes completos do perfil do usuário autenticado com base no token JWT atual.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dados do usuário retornados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado - Token ausente ou inválido", content = @Content)
    })
    public Usuario buscarUsuarioLogado() {
        return usuarioService.buscarPorId(AutenticacaoUtil.usuarioLogadoId());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar usuário por ID (Requer Autenticação)",
        description = "Retorna informações públicas de um usuário específico com base no seu ID único.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuário encontrado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    })
    public Usuario buscarPorId(
            @Parameter(description = "ID único do usuário", example = "1")
            @PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PutMapping("/me")
    @Operation(
        summary = "Atualizar meu perfil (Requer Autenticação)",
        description = "Atualiza os dados cadastrais do usuário logado atualmente.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content)
    })
    public Usuario atualizarMeuPerfil(@Valid @RequestBody Usuario usuario) {
        return usuarioService.atualizar(AutenticacaoUtil.usuarioLogadoId(), usuario);
    }

    @PostMapping(value = "/me/foto-perfil", consumes = "multipart/form-data")
    @Operation(
        summary = "Enviar foto de perfil (Requer Autenticação)",
        description = "Faz o upload de uma nova imagem para ser utilizada como foto de perfil do usuário logado.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Foto de perfil atualizada com sucesso", 
                     content = @Content(schema = @Schema(implementation = Usuario.class))),
        @ApiResponse(responseCode = "400", description = "Arquivo inválido ou ausente", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content)
    })
    public Usuario enviarFotoPerfil(
            @Parameter(description = "Arquivo de imagem (Multipart) da foto de perfil", required = true)
            @RequestParam("arquivo") MultipartFile arquivo) {
        return usuarioService.atualizarFotoPerfil(AutenticacaoUtil.usuarioLogadoId(), arquivo);
    }

    @DeleteMapping("/me")
    @Operation(
        summary = "Excluir minha conta (Requer Autenticação)",
        description = "Remove permanentemente a conta e os dados do usuário logado no sistema.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Conta excluída com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content)
    })
    public ResponseEntity<Void> removerMinhaConta() {
        usuarioService.remover(AutenticacaoUtil.usuarioLogadoId());
        return ResponseEntity.noContent().build();
    }
}