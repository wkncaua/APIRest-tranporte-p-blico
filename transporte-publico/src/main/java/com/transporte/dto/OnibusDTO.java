package com.transporte.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnibusDTO {

    private Long id;

    @NotBlank(message = "Placa é obrigatória")
    private String placa;

    @Min(value = 1, message = "Capacidade deve ser maior que 0")
    private int capacidade;

    @NotBlank(message = "Modelo é obrigatório")
    private String modelo;

    @Min(value = 1900, message = "Ano inválido")
    private int anoFabricacao;

    private boolean ativo;

    private Long linhaId;
    private String linhaNome;
}
