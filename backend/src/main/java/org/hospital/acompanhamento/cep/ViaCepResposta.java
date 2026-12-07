package org.hospital.acompanhamento.cep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Quando o CEP tem 8 dígitos mas não existe, o ViaCEP responde 200 com {"erro": true}.
@JsonIgnoreProperties(ignoreUnknown = true)
public record ViaCepResposta(String cep, String logradouro, String bairro, String localidade, String uf,
                             Boolean erro) {
}