package org.hospital.acompanhamento.integracao;

import com.jayway.jsonpath.JsonPath;
import org.hospital.acompanhamento.cep.CepService;
import org.hospital.acompanhamento.cep.Endereco;
import org.hospital.acompanhamento.excecao.CepNaoEncontradoExcecao;
import org.hospital.acompanhamento.paciente.PacienteRepository;
import org.hospital.acompanhamento.sinalvital.SinalVitalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FluxoInternacaoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private SinalVitalRepository sinalVitalRepository;

    // O ViaCEP é simulado para o teste não depender da internet.
    @MockitoBean
    private CepService cepService;

    @BeforeEach
    void prepararCenario() {
        sinalVitalRepository.deleteAll();
        pacienteRepository.deleteAll();
        when(cepService.buscarEndereco(anyString()))
                .thenReturn(new Endereco("01001000", "Praça da Sé", "Sé", "São Paulo", "SP"));
    }

    @Test
    void fluxoCompletoCadastroFebreEAlta() throws Exception {
        long id = cadastrar("529.982.247-25");

        // 37,7 não é febre
        registrarSinalVital(id, "37.7", "2026-12-06T08:00:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.febre").value(false));
        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].febre").value(false));

        // 37,8 é febre e o paciente passa a ser destacado na lista
        registrarSinalVital(id, "37.8", "2026-12-06T12:00:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.febre").value(true));
        mockMvc.perform(get("/api/pacientes"))
                .andExpect(jsonPath("$[0].febre").value(true));

        // histórico: mais recente primeiro
        mockMvc.perform(get("/api/pacientes/" + id + "/sinais-vitais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].febre").value(true))
                .andExpect(jsonPath("$[1].febre").value(false));

        // alta
        mockMvc.perform(post("/api/pacientes/" + id + "/alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.internado").value(false));

        // depois da alta não registra mais sinais vitais
        registrarSinalVital(id, "36.5", "2026-12-06T18:00:00")
                .andExpect(status().isConflict());

        // e o paciente sai da lista de internados
        mockMvc.perform(get("/api/pacientes"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void naoDevePermitirDoisPacientesComOMesmoCpf() throws Exception {
        cadastrar("529.982.247-25");

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPaciente("529.982.247-25")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRejeitarCpfInvalido() throws Exception {
        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPaciente("111.111.111-11")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cpf").exists());
    }

    @Test
    void deveMostrarErroClaroQuandoOCepNaoExiste() throws Exception {
        when(cepService.buscarEndereco(anyString())).thenThrow(new CepNaoEncontradoExcecao("99999999"));

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPaciente("529.982.247-25")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("99999999")));
    }

    @Test
    void deveRetornar404AoConsultarCepInexistente() throws Exception {
        when(cepService.buscarEndereco(anyString())).thenThrow(new CepNaoEncontradoExcecao("99999999"));

        mockMvc.perform(get("/api/cep/99999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("99999999")));
    }

    private long cadastrar(String cpf) throws Exception {
        String corpo = mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPaciente(cpf)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    private org.springframework.test.web.servlet.ResultActions registrarSinalVital(
            long pacienteId, String temperatura, String dataHora) throws Exception {
        String json = """
                {
                  "temperatura": %s,
                  "frequenciaCardiaca": 80,
                  "pressaoSistolica": 120,
                  "pressaoDiastolica": 80,
                  "dataHora": "%s"
                }
                """.formatted(temperatura, dataHora);
        return mockMvc.perform(post("/api/pacientes/" + pacienteId + "/sinais-vitais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String jsonPaciente(String cpf) {
        return """
                {
                  "nome": "Maria Souza",
                  "dataNascimento": "1980-05-12",
                  "cpf": "%s",
                  "cep": "01001-000",
                  "leito": "A-101",
                  "dataInternacao": "%s"
                }
                """.formatted(cpf, LocalDate.now().minusDays(1));
    }
}