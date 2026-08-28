package com.pedro.portal_ile_tech.model.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pedro.portal_ile_tech.model.enuns.Papel;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "Usuario", description = "Representa um usuário cadastrado no portal, podendo assumir diferentes papéis como usuário comum ou moderador.")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único do usuário", example = "1")
    private Long id;

    @Schema(description = "Nome completo do usuário", example = "Maria de Souza")
    private String nome;

    @Column(unique = true, nullable = false)
    @Schema(description = "E-mail de acesso e identificação do usuário", example = "maria@email.com")
    private String email;

    @JsonIgnore
    @Schema(description = "Hash criptografado da senha do usuário (não exibido nas respostas da API)")
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Schema(description = "Papel/Permissão de acesso do usuário no sistema", example = "USUARIO")
    private Papel papel = Papel.USUARIO;

    @Schema(description = "Caminho relativo da foto de perfil do usuário", example = "usuarios/uuid-foto.jpg")
    private String fotoPerfil;

    @Builder.Default
    @Schema(description = "Data e horário de cadastro do usuário na plataforma", example = "2026-06-06T12:00:00")
    private LocalDateTime criadoEm = LocalDateTime.now();

    @JsonIgnore
    @OneToMany(mappedBy = "dono", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @Schema(description = "Lista de entidades culturais gerenciadas por este usuário")
    private List<EntidadeBase> entidades = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @Schema(description = "Lista de artigos e publicações de cultura local escritos pelo usuário")
    private List<CulturaLocal> artigos = new ArrayList<>();
}