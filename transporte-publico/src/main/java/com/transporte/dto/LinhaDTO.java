package com.transporte.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LinhaDTO {

    private Long id;

    @NotBlank(message = "Número da linha é obrigatório")
    private String numero;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank(message = "Origem é obrigatória")
    private String origem;

    @NotBlank(message = "Destino é obrigatório")
    private String destino;

    private boolean ativa;
}
