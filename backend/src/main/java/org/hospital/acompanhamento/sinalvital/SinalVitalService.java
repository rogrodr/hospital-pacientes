package org.hospital.acompanhamento.sinalvital;

import org.hospital.acompanhamento.excecao.PacienteJaTeveAltaExcecao;
import org.hospital.acompanhamento.excecao.PacienteNaoEncontradoExcecao;
import org.hospital.acompanhamento.paciente.Paciente;
import org.hospital.acompanhamento.paciente.PacienteRepository;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalRequisicao;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalResposta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SinalVitalService {

    private final SinalVitalRepository sinalVitalRepository;
    private final PacienteRepository pacienteRepository;

    public SinalVitalService(SinalVitalRepository sinalVitalRepository,
                             PacienteRepository pacienteRepository) {
        this.sinalVitalRepository = sinalVitalRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional
    public SinalVitalResposta registrar(Long pacienteId, SinalVitalRequisicao requisicao) {
        Paciente paciente = buscarPaciente(pacienteId);

        // Regra: depois da alta não é possível registrar sinais vitais.
        if (!paciente.estaInternado()) {
            throw new PacienteJaTeveAltaExcecao(
                    "Paciente já recebeu alta. Não é possível registrar sinais vitais.");
        }

        SinalVital sinalVital = new SinalVital();
        sinalVital.setPaciente(paciente);
        sinalVital.setTemperatura(requisicao.temperatura());
        sinalVital.setFrequenciaCardiaca(requisicao.frequenciaCardiaca());
        sinalVital.setPressaoSistolica(requisicao.pressaoSistolica());
        sinalVital.setPressaoDiastolica(requisicao.pressaoDiastolica());
        sinalVital.setDataHora(requisicao.dataHora() != null ? requisicao.dataHora() : LocalDateTime.now());

        sinalVitalRepository.save(sinalVital);
        return SinalVitalResposta.de(sinalVital);
    }

    @Transactional(readOnly = true)
    public List<SinalVitalResposta> listarHistorico(Long pacienteId) {
        buscarPaciente(pacienteId);
        return sinalVitalRepository.findByPacienteIdOrderByDataHoraDesc(pacienteId)
                .stream()
                .map(SinalVitalResposta::de)
                .toList();
    }

    private Paciente buscarPaciente(Long pacienteId) {
        return pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new PacienteNaoEncontradoExcecao(pacienteId));
    }
}