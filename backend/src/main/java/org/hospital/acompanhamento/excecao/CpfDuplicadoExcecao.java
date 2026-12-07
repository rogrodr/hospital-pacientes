package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public class CpfDuplicadoExcecao extends ExcecaoDeNegocio {

    public CpfDuplicadoExcecao() {
        super("Já existe um paciente cadastrado com este CPF.", HttpStatus.CONFLICT);
    }
}