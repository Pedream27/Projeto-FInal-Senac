package com.pedro.portal_ile_tech.model.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.pedro.portal_ile_tech.model.enuns.TipoEntidade;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Perfil Cultural (EntidadeBase). Superclasse de IleTerreiro e Artista.
 * Estratégia JOINED: cada subclasse tem sua própria tabela, com PK = FK para entidade_base.
 */
@Entity
@Table(name = "entidade_base")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "tipo",
    visible = true
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = IleTerreiro.class, name = "ILE_TERREIRO"),
    @JsonSubTypes.Type(value = Artista.class, name = "ARTISTA")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Schema(name = "EntidadeBase", description = "Superclasse que representa os dados gerais de um perfil cultural cadastrado (terreiros ou artistas).")
public abstract class EntidadeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único da entidade cultural", example = "1")
    private Long id;

    @Schema(description = "Nome oficial ou social da entidade cultural ou artista", example = "Terreiro Exemplo de Axé")
    private String nome;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Descrição detalhada sobre a história, propósito e atividades da entidade", example = "Casa de tradição voltada ao culto...")
    private String descricao;

    @Schema(description = "Endereço físico completo da localização", example = "Rua das Flores, 123 - Bairro Centro")
    private String endereco;

    @Schema(description = "E-mail de contato institucional", example = "contato@terreiroexemplo.com")
    private String email;

    @Schema(description = "Telefone ou WhatsApp de contato", example = "(53) 99999-8888")
    private String telefone;

    @Schema(description = "Latitude geográfica para exibição no mapa interativo", example = "-31.765432")
    private Double latitude;

    @Schema(description = "Longitude geográfica para exibição no mapa interativo", example = "-52.345678")
    private Double longitude;

    @Builder.Default
    @Schema(description = "Indica se o cadastro já foi verificado e aprovado pela moderação", example = "false")
    private boolean verificado = false;

    @Builder.Default
    @Schema(description = "Data e horário em que o registro foi criado no sistema", example = "2026-06-06T10:00:00")
    private LocalDateTime criadoEm = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @JsonIgnore
    @Schema(description = "Usuário proprietário responsável pelo gerenciamento da entidade")
    private Usuario dono;

    @JsonIgnore
    @OneToMany(mappedBy = "entidade", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @Schema(description = "Lista de eventos vinculados a esta entidade")
    private List<Evento> eventos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(insertable = false, updatable = false)
    @Schema(description = "Tipo específico da entidade (ex: ILE_TERREIRO, ARTISTA)", example = "ILE_TERREIRO")
    private TipoEntidade tipo;

    @ElementCollection
    @CollectionTable(name = "entidade_fotos", joinColumns = @JoinColumn(name = "entidade_id"))
    @Column(name = "caminho_foto")
    @Builder.Default
    @Schema(description = "Lista de caminhos relativos para as fotos da galeria da entidade", example = "[\"/files/foto1.jpg\", \"/files/foto2.jpg\"]")
    private List<String> galeriaFotos = new ArrayList<>();
}