package com.pedro.portal_ile_tech.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.config.security.AutenticacaoUtil;
import com.pedro.portal_ile_tech.model.entities.Artista;
import com.pedro.portal_ile_tech.model.entities.EntidadeBase;
import com.pedro.portal_ile_tech.model.entities.IleTerreiro;
import com.pedro.portal_ile_tech.model.enuns.TipoEntidade;
import com.pedro.portal_ile_tech.services.EntidadeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/entidades")
@RequiredArgsConstructor
@Tag(name = "Entidades Culturais", description = "Gerenciamento, cadastro geográfico, verificação e consulta pública de Ilês/Terreiros e Artistas.")
public class EntidadeController {
 
    private final EntidadeService entidadeService;
 
    @GetMapping
    @Operation(
        summary = "Listar entidades culturais",
        description = "Retorna uma lista pública contendo todas as entidades cadastradas. Permite filtrar opcionalmente pelo tipo (ex: ILE_TERREIRO ou ARTISTA)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    public List<EntidadeBase> listar(
            @Parameter(description = "Filtro opcional por tipo de entidade", example = "ILE_TERREIRO")
            @RequestParam(required = false) TipoEntidade tipo) {
        return tipo == null ? entidadeService.listarTodas() : entidadeService.listarPorTipo(tipo);
    }
 
    @GetMapping("/pendentes")
    @Operation(
        summary = "Listar entidades pendentes de verificação (Apenas Moderador)",
        description = "Retorna a lista de cadastros que ainda aguardam aprovação e validação por parte da moderação do portal.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pendentes retornada com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Requer papel de MODERADOR", content = @Content)
    })
    public List<EntidadeBase> listarPendentesDeVerificacao() {
        return entidadeService.listarPendentesDeVerificacao();
    }
 
    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar entidade por ID",
        description = "Retorna os detalhes completos de um terreiro ou artista específico com base no seu ID único."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Entidade encontrada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Entidade não encontrada", content = @Content)
    })
    public EntidadeBase buscarPorId(
            @Parameter(description = "ID único da entidade", example = "1")
            @PathVariable Long id) {
        return entidadeService.buscarPorId(id);
    }
 
    @PostMapping("/ile-terreiro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Cadastrar novo Ilê/Terreiro (Requer Autenticação)",
        description = "Cria um novo registro de terreiro vinculado ao usuário logado (obtido automaticamente do token JWT).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Terreiro cadastrado com sucesso", 
                     content = @Content(schema = @Schema(implementation = IleTerreiro.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado - Token JWT ausente ou expirado", content = @Content)
    })
    public IleTerreiro criarIleTerreiro(@Valid @RequestBody IleTerreiro ileTerreiro) {
        return entidadeService.criarIleTerreiro(AutenticacaoUtil.usuarioLogadoId(), ileTerreiro);
    }
 
    @PostMapping("/artista")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Cadastrar novo Artista (Requer Autenticação)",
        description = "Cria um novo registro de artista local vinculado ao usuário autenticado atual.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Artista cadastrado com sucesso", 
                     content = @Content(schema = @Schema(implementation = Artista.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content)
    })
    public Artista criarArtista(@Valid @RequestBody Artista artista) {
        return entidadeService.criarArtista(AutenticacaoUtil.usuarioLogadoId(), artista);
    }
 
    @PostMapping(value = "/{id}/fotos", consumes = "multipart/form-data")
    @Operation(
        summary = "Enviar fotos para a galeria (Requer Autenticação)",
        description = "Faz o upload de uma ou mais imagens para a galeria da entidade. Permitido apenas para o dono do perfil ou um moderador.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Fotos enviadas e associadas com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Usuário não é o proprietário", content = @Content),
        @ApiResponse(responseCode = "404", description = "Entidade não encontrada", content = @Content)
    })
    public EntidadeBase enviarFotos(
            @Parameter(description = "ID único da entidade", example = "1")
            @PathVariable Long id, 
            @Parameter(description = "Lista de arquivos de imagem (Multipart) para upload", required = true)
            @RequestParam("arquivos") List<MultipartFile> arquivos) {
        return entidadeService.adicionarFotos(id, arquivos, AutenticacaoUtil.usuarioLogado());
    }
 
    @PatchMapping("/{id}/verificar")
    @Operation(
        summary = "Verificar / Aprovar entidade (Apenas Moderador)",
        description = "Altera o status do cadastro para verificado, permitindo que a casa ou artista apareça de forma oficial no mapa público.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Entidade verificada com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - Requer perfil de MODERADOR", content = @Content),
        @ApiResponse(responseCode = "404", description = "Entidade não encontrada", content = @Content)
    })
    public EntidadeBase verificar(
            @Parameter(description = "ID único da entidade a ser verificada", example = "1")
            @PathVariable Long id) {
        return entidadeService.verificar(id);
    }
 
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover entidade cultural (Requer Autenticação)",
        description = "Exclui permanentemente o registro da entidade. O usuário precisa ser o proprietário ou moderador.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Entidade removida com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Entidade não encontrada", content = @Content)
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID único da entidade a ser removida", example = "1")
            @PathVariable Long id) {
        entidadeService.remover(id, AutenticacaoUtil.usuarioLogado());
        return ResponseEntity.noContent().build();
    }
}