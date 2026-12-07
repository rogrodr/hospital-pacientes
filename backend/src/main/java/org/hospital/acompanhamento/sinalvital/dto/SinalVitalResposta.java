package org.hospital.acompanhamento.sinalvital.dto;

import org.hospital.acompanhamento.sinalvital.SinalVital;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SinalVitalResposta(
        Long id,
        BigDecimal temperatura,
        Integer frequenciaCardiaca,
        Integer pressaoSistolica,
        Integer pressaoDiastolica,
        LocalDateTime dataHora,
        boolean febre
) {

    public static SinalVitalResposta de(SinalVital sinalVital) {
        return new SinalVitalResposta(
                sinalVital.getId(),
                sinalVital.getTemperatura(),
                sinalVital.getFrequenciaCardiaca(),
                sinalVital.getPressaoSistolica(),
                sinalVital.getPressaoDiastolica(),
                sinalVital.getDataHora(),
                sinalVital.isFebre()
        );
    }
}