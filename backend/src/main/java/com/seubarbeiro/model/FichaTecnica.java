package com.seubarbeiro.model;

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

    /** Estilo de corte preferido (degradê, social, navalhado...). */
    private String estiloPreferido;
    /** Liso, ondulado, cacheado ou crespo. */
    private String tipoCabelo;
    /** Modelo e medida da barba. */
    private String barba;
    private String alergias;

    /** Máquina, pente e tesoura usados nos cortes anteriores. */
    @Column(columnDefinition = "TEXT")
    private String historicoCortes;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
