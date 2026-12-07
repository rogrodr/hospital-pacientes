package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class CepInvalidoExcecao extends ExcecaoDeNegocio {

    public CepInvalidoExcecao() {
        super("CEP inválido. Informe os 8 dígitos do CEP.", HttpStatus.BAD_REQUEST);
    }
}