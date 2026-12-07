package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class PacienteJaTeveAltaExcecao extends ExcecaoDeNegocio {

    public PacienteJaTeveAltaExcecao(String mensagem) {
        super(mensagem, HttpStatus.CONFLICT);
    }
}