package com.pedro.portal_ile_tech.model.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "artista")
@PrimaryKeyJoinColumn(name = "entidade_id")
@DiscriminatorValue("ARTISTA")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Schema(name = "Artista", description = "Representa um artista local cadastrado na plataforma, herdando os dados básicos de EntidadeBase.")
public class Artista extends EntidadeBase {

    @Schema(description = "Área de atuação artística do profissional", example = "Música Tradicional / Percussão")
    private String areaAtuacao;

    @Schema(description = "Link para o portfólio, site ou redes sociais do artista", example = "https://instagram.com/artista_exemplo")
    private String linkPortfolio;
}