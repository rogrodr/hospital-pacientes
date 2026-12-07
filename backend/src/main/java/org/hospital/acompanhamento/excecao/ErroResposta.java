package org.hospital.acompanhamento.excecao;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResposta(String mensagem, Map<String, String> campos) {

    public static ErroResposta de(String mensagem) {
        return new ErroResposta(mensagem, null);
    }
}