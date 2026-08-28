package com.pedro.portal_ile_tech.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.config.security.AutenticacaoUtil;
import com.pedro.portal_ile_tech.model.entities.Evento;
import com.pedro.portal_ile_tech.services.EventoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
@Tag(name = "Eventos Culturais", description = "Gerenciamento e consulta pública de festas, rituais e atividades promovidas pelas entidades.")
public class EventoController {

    private final EventoService eventoService;

    @GetMapping
    @Operation(
        summary = "Listar próximos eventos",
        description = "Retorna uma lista pública contendo todos os eventos futuros e programados na plataforma."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de eventos retornada com sucesso")
    })
    public List<Evento> listarProximos() {
        return eventoService.listarProximos();
    }

    @GetMapping("/entidade/{entidadeId}")
    @Operation(
        summary = "Listar eventos por entidade",
        description = "Retorna todos os eventos vinculados a uma entidade cultural ou artista específico com base no ID da entidade."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Entidade não encontrada", content = @Content)
    })
    public List<Evento> listarPorEntidade(
            @Parameter(description = "ID único da entidade promotora", example = "1")
            @PathVariable Long entidadeId) {
        return eventoService.listarPorEntidade(entidadeId);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar evento por ID",
        description = "Retorna os detalhes completos de um evento específico com base no seu ID único."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Evento encontrado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Evento não encontrado", content = @Content)
    })
    public Evento buscarPorId(
            @Parameter(description = "ID único do evento", example = "1")
            @PathVariable Long id) {
        return eventoService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Criar novo evento (Requer Autenticação)",
        description = "Cadastra um novo evento vinculado a uma entidade. Apenas o dono da entidade ou um moderador pode realizar esta ação.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Evento criado com sucesso", 
                     content = @Content(schema = @Schema(implementation = Evento.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado - Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Usuário não tem permissão nesta entidade", content = @Content)
    })
    public Evento criar(
            @Parameter(description = "ID da entidade que está promovendo o evento", example = "1", required = true)
            @RequestParam Long entidadeId, 
            @Valid @RequestBody Evento evento) {
        return eventoService.criar(entidadeId, evento, AutenticacaoUtil.usuarioLogado());
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar evento existente (Requer Autenticação)",
        description = "Atualiza os dados de um evento existente. Requer que o usuário logado seja o proprietário da entidade promotora ou moderador.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Evento atualizado com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Evento não encontrado", content = @Content)
    })
    public Evento atualizar(
            @Parameter(description = "ID único do evento a ser atualizado", example = "1")
            @PathVariable Long id, 
            @Valid @RequestBody Evento evento) {
        return eventoService.atualizar(id, evento, AutenticacaoUtil.usuarioLogado());
    }

    @PostMapping(value = "/{id}/fotos", consumes = "multipart/form-data")
    @Operation(
        summary = "Enviar fotos para o evento (Requer Autenticação)",
        description = "Faz o upload de uma ou mais imagens para a galeria de fotos de um evento específico.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Fotos enviadas com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Evento não encontrado", content = @Content)
    })
    public Evento enviarFotos(
            @Parameter(description = "ID único do evento", example = "1")
            @PathVariable Long id, 
            @Parameter(description = "Lista de arquivos de imagem (Multipart) para upload", required = true)
            @RequestParam("arquivos") List<MultipartFile> arquivos) {
        return eventoService.adicionarFotos(id, arquivos, AutenticacaoUtil.usuarioLogado());
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover evento (Requer Autenticação)",
        description = "Exclui permanentemente um evento do sistema.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Evento removido com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Evento não encontrado", content = @Content)
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID único do evento a ser removido", example = "1")
            @PathVariable Long id) {
        eventoService.remover(id, AutenticacaoUtil.usuarioLogado());
        return ResponseEntity.noContent().build();
    }
}