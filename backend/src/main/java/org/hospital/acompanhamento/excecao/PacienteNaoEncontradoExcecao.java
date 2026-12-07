package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class PacienteNaoEncontradoExcecao extends ExcecaoDeNegocio {

    public PacienteNaoEncontradoExcecao(Long id) {
        super("Paciente " + id + " não encontrado.", HttpStatus.NOT_FOUND);
    }
}