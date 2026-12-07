package org.hospital.acompanhamento.sinalvital;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SinalVitalTest {

    @ParameterizedTest(name = "temperatura {0} -> febre = {1}")
    @CsvSource({
            "36.5, false",
            "37.7, false",
            "37.8, true",
            "37.80, true",
            "38.0, true",
            "40.2, true"
    })
    void deveClassificarFebreAPartirDe37virgula8(String temperatura, boolean febreEsperada) {
        SinalVital sinalVital = new SinalVital();
        sinalVital.setTemperatura(new BigDecimal(temperatura));

        assertEquals(febreEsperada, sinalVital.isFebre());
    }
}