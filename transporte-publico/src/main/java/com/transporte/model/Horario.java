package com.transporte.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Table(name = "horarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalTime horarioSaida;

    @Column(nullable = false)
    private LocalTime horarioChegada;

    @Column(nullable = false)
    private String diaSemana; // EX: "SEG-SEX", "SAB", "DOM"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linha_id", nullable = false)
    private Linha linha;
}
