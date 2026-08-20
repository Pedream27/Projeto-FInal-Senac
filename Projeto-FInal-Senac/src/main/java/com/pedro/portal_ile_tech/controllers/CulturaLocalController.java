package com.pedro.portal_ile_tech.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pedro.portal_ile_tech.config.security.AutenticacaoUtil;
import com.pedro.portal_ile_tech.model.entities.CulturaLocal;
import com.pedro.portal_ile_tech.model.enuns.Categoria;
import com.pedro.portal_ile_tech.services.CulturaLocalService;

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
@RequestMapping("/api/cultura-local")
@RequiredArgsConstructor
@Tag(name = "Cultura Local", description = "Gerenciamento e consulta de artigos, postagens e conteúdos informativos sobre cultura local.")
public class CulturaLocalController {

    private final CulturaLocalService culturaLocalService;

    @GetMapping
    @Operation(
        summary = "Listar artigos ou postagens",
        description = "Retorna uma lista pública contendo todas as postagens de cultura local. Permite filtrar opcionalmente por categoria."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    public List<CulturaLocal> listar(
            @Parameter(description = "Filtro opcional por categoria da postagem", example = "ARTIGO")
            @RequestParam(required = false) Categoria categoria) {
        return categoria == null ? culturaLocalService.listarTodos() : culturaLocalService.listarPorCategoria(categoria);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar artigo por ID",
        description = "Retorna os detalhes de uma postagem específica de cultura local com base no seu ID único."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Postagem encontrada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Postagem não encontrada", content = @Content)
    })
    public CulturaLocal buscarPorId(
            @Parameter(description = "ID único da postagem", example = "1")
            @PathVariable Long id) {
        return culturaLocalService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Criar nova postagem (Requer Autenticação)",
        description = "Cria e publica um novo artigo de cultura local vinculado ao usuário autenticado atualmente.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Postagem criada com sucesso", 
                     content = @Content(schema = @Schema(implementation = CulturaLocal.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado - Token ausente ou inválido", content = @Content)
    })
    public CulturaLocal criar(@Valid @RequestBody CulturaLocal artigo) {
        return culturaLocalService.criar(AutenticacaoUtil.usuarioLogadoId(), artigo);
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar postagem existente (Requer Autenticação)",
        description = "Atualiza os dados de um artigo de cultura local existente. O usuário logado deve ser o autor ou possuir permissão.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Postagem atualizada com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Usuário não tem permissão para alterar este artigo", content = @Content),
        @ApiResponse(responseCode = "404", description = "Postagem não encontrada", content = @Content)
    })
    public CulturaLocal atualizar(
            @Parameter(description = "ID único da postagem a ser atualizada", example = "1")
            @PathVariable Long id, 
            @Valid @RequestBody CulturaLocal artigo) {
        return culturaLocalService.atualizar(id, artigo, AutenticacaoUtil.usuarioLogado());
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover postagem (Requer Autenticação)",
        description = "Exclui permanentemente uma postagem de cultura local do sistema.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Postagem removida com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Postagem não encontrada", content = @Content)
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID único da postagem a ser removida", example = "1")
            @PathVariable Long id) {
        culturaLocalService.remover(id, AutenticacaoUtil.usuarioLogado());
        return ResponseEntity.noContent().build();
    }
}