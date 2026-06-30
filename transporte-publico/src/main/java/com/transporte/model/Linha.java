package com.transporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "linhas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Linha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Número da linha é obrigatório")
    @Column(nullable = false, unique = true)
    private String numero;

    @NotBlank(message = "Nome da linha é obrigatório")
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String origem;

    @Column(nullable = false)
    private String destino;

    @Column(nullable = false)
    private boolean ativa = true;

    @OneToMany(mappedBy = "linha", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Onibus> onibus;

    @OneToMany(mappedBy = "linha", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Horario> horarios;
}
