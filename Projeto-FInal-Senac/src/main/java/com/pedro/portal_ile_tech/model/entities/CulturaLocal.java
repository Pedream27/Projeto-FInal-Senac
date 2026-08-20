package com.pedro.portal_ile_tech.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pedro.portal_ile_tech.model.enuns.Categoria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cultura_local")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "CulturaLocal", description = "Representa uma postagem, artigo ou registro de cultura local publicado na plataforma.")
public class CulturaLocal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único da publicação de cultura local", example = "1")
    private Long id;

    @Schema(description = "Título principal da postagem", example = "A Importância da Tradição Oral na Comunidade")
    private String titulo;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Conteúdo completo ou corpo do texto da publicação", example = "Texto detalhado sobre a história e relevância das práticas culturais...")
    private String conteudo;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Categoria à qual a publicação pertence", example = "ARTIGO")
    private Categoria categoria;

    @Builder.Default
    @Schema(description = "Data e horário em que a postagem foi realizada", example = "2026-06-06T14:30:00")
    private LocalDateTime dataPublicacao = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    @JsonIgnoreProperties({"entidades", "artigos", "senhaHash"})
    @Schema(description = "Usuário responsável pela criação e autoria da postagem")
    private Usuario autor;
}