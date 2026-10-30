package com.lumina.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotos_ficha")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FotoFicha {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ficha_id")
    private FichaTecnica ficha;

    /** ANTES ou DEPOIS */
    private String tipo;
    private String arquivo;
    private String legenda;
    private LocalDateTime dataHora;
}
