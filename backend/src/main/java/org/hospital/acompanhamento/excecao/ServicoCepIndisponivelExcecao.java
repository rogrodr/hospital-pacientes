package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class ServicoCepIndisponivelExcecao extends ExcecaoDeNegocio {

    public ServicoCepIndisponivelExcecao() {
        super("Não foi possível consultar o CEP agora. Tente novamente em instantes.",
                HttpStatus.SERVICE_UNAVAILABLE);
    }
}