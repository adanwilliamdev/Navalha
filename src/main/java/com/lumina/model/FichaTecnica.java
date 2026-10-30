package com.lumina.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fichas_tecnicas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FichaTecnica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "cliente_id", unique = true)
    private Cliente cliente;

    private String tipo;

    @Column(columnDefinition = "TEXT")
    private String historicoQuimicas;
    private String porosidade;
    private String alergias;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
