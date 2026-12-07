package org.hospital.acompanhamento.paciente;

import org.hospital.acompanhamento.cep.CepService;
import org.hospital.acompanhamento.cep.Endereco;
import org.hospital.acompanhamento.excecao.CepNaoEncontradoExcecao;
import org.hospital.acompanhamento.excecao.CpfDuplicadoExcecao;
import org.hospital.acompanhamento.excecao.PacienteJaTeveAltaExcecao;
import org.hospital.acompanhamento.paciente.dto.CadastroPacienteRequisicao;
import org.hospital.acompanhamento.paciente.dto.PacienteResposta;
import org.hospital.acompanhamento.sinalvital.SinalVital;
import org.hospital.acompanhamento.sinalvital.SinalVitalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private SinalVitalRepository sinalVitalRepository;

    @Mock
    private CepService cepService;

    @InjectMocks
    private PacienteService pacienteService;

    @Test
    void naoDeveCadastrarDoisPacientesComOMesmoCpf() {
        when(pacienteRepository.existsByCpf("52998224725")).thenReturn(true);

        assertThrows(CpfDuplicadoExcecao.class, () -> pacienteService.cadastrar(requisicao("529.982.247-25")));

        verifyNoInteractions(cepService);
        verify(pacienteRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveCadastrarComCpfSoComNumerosEEnderecoVindoDoCep() {
        when(cepService.buscarEndereco(anyString()))
                .thenReturn(new Endereco("01001000", "Praça da Sé", "Sé", "São Paulo", "SP"));

        PacienteResposta resposta = pacienteService.cadastrar(requisicao("529.982.247-25"));

        ArgumentCaptor<Paciente> captor = ArgumentCaptor.forClass(Paciente.class);
        verify(pacienteRepository).saveAndFlush(captor.capture());
        Paciente salvo = captor.getValue();

        assertEquals("52998224725", salvo.getCpf());
        assertEquals("01001000", salvo.getCep());
        assertEquals("Praça da Sé", salvo.getLogradouro());
        assertEquals("São Paulo", salvo.getCidade());
        assertEquals("SP", salvo.getUf());
        assertTrue(resposta.internado());
        assertFalse(resposta.febre());
    }

    @Test
    void naoDeveCadastrarQuandoOCepNaoExiste() {
        when(cepService.buscarEndereco(anyString())).thenThrow(new CepNaoEncontradoExcecao("99999999"));

        assertThrows(CepNaoEncontradoExcecao.class, () -> pacienteService.cadastrar(requisicao("529.982.247-25")));

        verify(pacienteRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveDarAltaEMarcarComoNaoInternado() {
        Paciente paciente = pacienteInternado();
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));

        PacienteResposta resposta = pacienteService.darAlta(1L);

        assertFalse(resposta.internado());
        assertNotNull(resposta.dataAlta());
    }

    @Test
    void naoDeveDarAltaParaQuemJaTeveAlta() {
        Paciente paciente = pacienteInternado();
        paciente.darAlta(LocalDateTime.now());
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));

        assertThrows(PacienteJaTeveAltaExcecao.class, () -> pacienteService.darAlta(1L));
    }

    @Test
    void deveDestacarFebreQuandoUltimoSinalVitalEstaCom37virgula8OuMais() {
        when(pacienteRepository.findByDataAltaIsNullOrderByNomeAsc()).thenReturn(List.of(pacienteInternado()));
        SinalVital comFebre = new SinalVital();
        comFebre.setTemperatura(new BigDecimal("37.8"));
        when(sinalVitalRepository.findFirstByPacienteIdOrderByDataHoraDesc(any()))
                .thenReturn(Optional.of(comFebre));

        List<PacienteResposta> lista = pacienteService.listar(true);

        assertEquals(1, lista.size());
        assertTrue(lista.get(0).febre());
    }

    @Test
    void naoDeveDestacarFebreQuandoUltimoSinalVitalEstaAbaixoDe37virgula8() {
        when(pacienteRepository.findByDataAltaIsNullOrderByNomeAsc()).thenReturn(List.of(pacienteInternado()));
        SinalVital normal = new SinalVital();
        normal.setTemperatura(new BigDecimal("37.7"));
        when(sinalVitalRepository.findFirstByPacienteIdOrderByDataHoraDesc(any()))
                .thenReturn(Optional.of(normal));

        List<PacienteResposta> lista = pacienteService.listar(true);

        assertFalse(lista.get(0).febre());
    }

    private CadastroPacienteRequisicao requisicao(String cpf) {
        return new CadastroPacienteRequisicao(
                "Maria Souza",
                LocalDate.of(1980, 5, 12),
                cpf,
                "01001-000",
                "A-101",
                LocalDate.now().minusDays(1)
        );
    }

    private Paciente pacienteInternado() {
        Paciente paciente = new Paciente();
        paciente.setNome("Maria Souza");
        paciente.setDataNascimento(LocalDate.of(1980, 5, 12));
        paciente.setCpf("52998224725");
        paciente.setCep("01001000");
        paciente.setLeito("A-101");
        paciente.setDataInternacao(LocalDate.now().minusDays(1));
        return paciente;
    }
}