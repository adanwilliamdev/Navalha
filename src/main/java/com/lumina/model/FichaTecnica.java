package com.lumina.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "fichas_tecnicas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FichaTecnica implements Identificavel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Cliente é obrigatório")
    @ManyToOne(optional = false)
    private Cliente cliente;

    private String tipo;

    @Column(columnDefinition = "TEXT")
    private String historicoQuimicas;
    private String porosidade;
    private String alergias;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
