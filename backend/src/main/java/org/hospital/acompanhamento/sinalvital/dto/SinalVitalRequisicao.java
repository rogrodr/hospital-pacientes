package org.hospital.acompanhamento.sinalvital.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SinalVitalRequisicao(

        @NotNull(message = "Temperatura é obrigatória.")
        @DecimalMin(value = "30.0", message = "Temperatura deve ser no mínimo 30,0 °C.")
        @DecimalMax(value = "45.0", message = "Temperatura deve ser no máximo 45,0 °C.")
        @Digits(integer = 2, fraction = 1, message = "Temperatura deve ter no máximo uma casa decimal.")
        BigDecimal temperatura,

        @NotNull(message = "Frequência cardíaca é obrigatória.")
        @Min(value = 20, message = "Frequência cardíaca deve ser no mínimo 20 bpm.")
        @Max(value = 250, message = "Frequência cardíaca deve ser no máximo 250 bpm.")
        Integer frequenciaCardiaca,

        @NotNull(message = "Pressão sistólica é obrigatória.")
        @Min(value = 40, message = "Pressão sistólica deve ser no mínimo 40.")
        @Max(value = 300, message = "Pressão sistólica deve ser no máximo 300.")
        Integer pressaoSistolica,

        @NotNull(message = "Pressão diastólica é obrigatória.")
        @Min(value = 20, message = "Pressão diastólica deve ser no mínimo 20.")
        @Max(value = 200, message = "Pressão diastólica deve ser no máximo 200.")
        Integer pressaoDiastolica,

        // Opcional: se não vier, o service usa o momento atual.
        LocalDateTime dataHora
) {
}