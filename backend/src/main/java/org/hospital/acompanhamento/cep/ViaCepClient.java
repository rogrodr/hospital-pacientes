package org.hospital.acompanhamento.cep;

import org.hospital.acompanhamento.excecao.CepNaoEncontradoExcecao;
import org.hospital.acompanhamento.excecao.ServicoCepIndisponivelExcecao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ViaCepClient {

    private final RestClient restClient;

    public ViaCepClient(@Value("${viacep.url:https://viacep.com.br/ws}") String urlBase) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(3000);
        fabrica.setReadTimeout(3000);
        this.restClient = RestClient.builder()
                .baseUrl(urlBase)
                .requestFactory(fabrica)
                .build();
    }

    public Endereco consultar(String cep) {
        ViaCepResposta resposta;
        try {
            resposta = restClient.get()
                    .uri("/{cep}/json/", cep)
                    .retrieve()
                    .body(ViaCepResposta.class);
        } catch (RestClientException e) {
            throw new ServicoCepIndisponivelExcecao();
        }

        if (resposta == null || Boolean.TRUE.equals(resposta.erro())) {
            throw new CepNaoEncontradoExcecao(cep);
        }
        return new Endereco(cep, resposta.logradouro(), resposta.bairro(), resposta.localidade(), resposta.uf());
    }
}