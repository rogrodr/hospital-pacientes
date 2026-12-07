package org.hospital.acompanhamento.sinalvital;

import org.hospital.acompanhamento.excecao.PacienteJaTeveAltaExcecao;
import org.hospital.acompanhamento.excecao.PacienteNaoEncontradoExcecao;
import org.hospital.acompanhamento.paciente.Paciente;
import org.hospital.acompanhamento.paciente.PacienteRepository;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalRequisicao;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalResposta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SinalVitalServiceTest {

    @Mock
    private SinalVitalRepository sinalVitalRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private SinalVitalService sinalVitalService;

    @Test
    void deveRegistrarSinalVitalParaPacienteInternado() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(pacienteInternado()));

        SinalVitalResposta resposta = sinalVitalService.registrar(1L, requisicao("36.6", null));

        ArgumentCaptor<SinalVital> captor = ArgumentCaptor.forClass(SinalVital.class);
        verify(sinalVitalRepository).save(captor.capture());
        assertEquals(new BigDecimal("36.6"), captor.getValue().getTemperatura());
        assertEquals(80, captor.getValue().getFrequenciaCardiaca());
        assertFalse(resposta.febre());
    }

    @Test
    void deveMarcarRegistroComoFebreQuandoTemperaturaForIgualOuMaiorQue37virgula8() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(pacienteInternado()));

        SinalVitalResposta resposta = sinalVitalService.registrar(1L, requisicao("37.8", null));

        assertTrue(resposta.febre());
    }

    @Test
    void deveUsarOMomentoAtualQuandoADataHoraNaoForInformada() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(pacienteInternado()));

        SinalVitalResposta resposta = sinalVitalService.registrar(1L, requisicao("36.6", null));

        assertNotNull(resposta.dataHora());
    }

    @Test
    void naoDeveRegistrarSinalVitalDepoisDaAlta() {
        Paciente paciente = pacienteInternado();
        paciente.darAlta(LocalDateTime.now());
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));

        assertThrows(PacienteJaTeveAltaExcecao.class,
                () -> sinalVitalService.registrar(1L, requisicao("36.6", null)));

        verify(sinalVitalRepository, never()).save(any());
    }

    @Test
    void deveFalharQuandoOPacienteNaoExiste() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PacienteNaoEncontradoExcecao.class,
                () -> sinalVitalService.registrar(99L, requisicao("36.6", null)));
    }

    private SinalVitalRequisicao requisicao(String temperatura, LocalDateTime dataHora) {
        return new SinalVitalRequisicao(new BigDecimal(temperatura), 80, 120, 80, dataHora);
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