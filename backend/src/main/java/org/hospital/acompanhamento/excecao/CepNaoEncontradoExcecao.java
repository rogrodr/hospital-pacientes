package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class CepNaoEncontradoExcecao extends ExcecaoDeNegocio {

    public CepNaoEncontradoExcecao(String cep) {
        super("CEP " + cep + " não encontrado.", HttpStatus.NOT_FOUND);
    }
}