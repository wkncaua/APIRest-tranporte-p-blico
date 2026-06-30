package com.transporte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorarioDTO {

    private Long id;

    @NotNull(message = "Horário de saída é obrigatório")
    private LocalTime horarioSaida;

    @NotNull(message = "Horário de chegada é obrigatório")
    private LocalTime horarioChegada;

    @NotBlank(message = "Dia da semana é obrigatório")
    private String diaSemana;

    @NotNull(message = "Linha é obrigatória")
    private Long linhaId;

    private String linhaNome;
}
