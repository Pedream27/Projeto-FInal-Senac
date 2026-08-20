package com.pedro.portal_ile_tech.model.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "eventos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "Evento", description = "Representa um evento cultural, festa, ritual ou atividade promovida por uma entidade ou artista.")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único do evento", example = "1")
    private Long id;

    @Schema(description = "Título principal do evento", example = "Festa Tradicional de Xangô")
    private String titulo;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Descrição detalhada sobre a programação e objetivos do evento", example = "Celebração aberta à comunidade com rituais tradicionais...")
    private String descricao;

    @Schema(description = "Data e horário de realização do evento", example = "2026-08-25T19:00:00")
    private LocalDateTime dataHora;

    @Schema(description = "Local físico onde o evento ocorrerá", example = "Sede do Terreiro - Rua Principal, 45")
    private String local;

    // Vínculo com o Ilê/Terreiro ou Artista que promove o evento
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entidade_id", nullable = false)
    @Schema(description = "Entidade cultural ou artista responsável pela promoção do evento")
    private EntidadeBase entidade;

    // Fotos do evento (caminhos relativos de arquivos, servidos via /files/**)
    @ElementCollection
    @CollectionTable(name = "evento_fotos", joinColumns = @JoinColumn(name = "evento_id"))
    @Column(name = "caminho_foto")
    @Builder.Default
    @Schema(description = "Lista de caminhos relativos para as fotos do evento", example = "[\"/files/evento1.jpg\", \"/files/evento2.jpg\"]")
    private List<String> fotos = new ArrayList<>();
}