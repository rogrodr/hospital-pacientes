package org.hospital.acompanhamento.excecao;

import org.springframework.http.HttpStatus;

public abstract class ExcecaoDeNegocio extends RuntimeException {

    private final HttpStatus status;

    protected ExcecaoDeNegocio(String mensagem, HttpStatus status) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}