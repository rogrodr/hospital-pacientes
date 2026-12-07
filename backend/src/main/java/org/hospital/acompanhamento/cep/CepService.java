package org.hospital.acompanhamento.cep;

import org.hospital.acompanhamento.excecao.CepInvalidoExcecao;
import org.springframework.stereotype.Service;

@Service
public class CepService {

    private final ViaCepClient viaCepClient;

    public CepService(ViaCepClient viaCepClient) {
        this.viaCepClient = viaCepClient;
    }

    public Endereco buscarEndereco(String cep) {
        String digitos = cep == null ? "" : cep.replaceAll("\\D", "");
        if (digitos.length() != 8) {
            throw new CepInvalidoExcecao();
        }
        return viaCepClient.consultar(digitos);
    }
}