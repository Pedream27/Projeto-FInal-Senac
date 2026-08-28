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

import java.time.LocalDate;

@Entity
@Table(name = "ile_terreiro")
@PrimaryKeyJoinColumn(name = "entidade_id")
@DiscriminatorValue("ILE_TERREIRO")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Schema(name = "IleTerreiro", description = "Representa um Ilê ou Terreiro cadastrado na plataforma, herdando os dados básicos de EntidadeBase.")
public class IleTerreiro extends EntidadeBase {

    @Schema(description = "Nação ou tradição cultuada pelo terreiro", example = "Ketu")
    private String nacaoTradicao;

    @Schema(description = "Data oficial de fundação da casa religiosa", example = "1985-05-13")
    private LocalDate dataFundacao;

}