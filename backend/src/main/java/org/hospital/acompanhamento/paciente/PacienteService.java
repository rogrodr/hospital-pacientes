package org.hospital.acompanhamento.paciente;

import org.hospital.acompanhamento.cep.CepService;
import org.hospital.acompanhamento.cep.Endereco;
import org.hospital.acompanhamento.excecao.CpfDuplicadoExcecao;
import org.hospital.acompanhamento.excecao.PacienteJaTeveAltaExcecao;
import org.hospital.acompanhamento.excecao.PacienteNaoEncontradoExcecao;
import org.hospital.acompanhamento.paciente.dto.CadastroPacienteRequisicao;
import org.hospital.acompanhamento.paciente.dto.PacienteResposta;
import org.hospital.acompanhamento.sinalvital.SinalVital;
import org.hospital.acompanhamento.sinalvital.SinalVitalRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final SinalVitalRepository sinalVitalRepository;
    private final CepService cepService;

    public PacienteService(PacienteRepository pacienteRepository,
                           SinalVitalRepository sinalVitalRepository,
                           CepService cepService) {
        this.pacienteRepository = pacienteRepository;
        this.sinalVitalRepository = sinalVitalRepository;
        this.cepService = cepService;
    }

    // Sem @Transactional de propósito: a chamada HTTP ao ViaCEP não deve segurar uma conexão do banco.
    public PacienteResposta cadastrar(CadastroPacienteRequisicao requisicao) {
        String cpf = requisicao.cpf().replaceAll("\\D", "");

        // Verifica o CPF antes de consultar o ViaCEP para não fazer uma chamada externa à toa.
        if (pacienteRepository.existsByCpf(cpf)) {
            throw new CpfDuplicadoExcecao();
        }

        Endereco endereco = cepService.buscarEndereco(requisicao.cep());

        Paciente paciente = new Paciente();
        paciente.setNome(requisicao.nome().trim());
        paciente.setDataNascimento(requisicao.dataNascimento());
        paciente.setCpf(cpf);
        paciente.setCep(endereco.cep());
        paciente.setLogradouro(endereco.logradouro());
        paciente.setBairro(endereco.bairro());
        paciente.setCidade(endereco.cidade());
        paciente.setUf(endereco.uf());
        paciente.setLeito(requisicao.leito().trim());
        paciente.setDataInternacao(requisicao.dataInternacao());

        try {
            pacienteRepository.saveAndFlush(paciente);
        } catch (DataIntegrityViolationException e) {
            // Duas requisições simultâneas com o mesmo CPF: a restrição UNIQUE do banco barra a segunda.
            throw new CpfDuplicadoExcecao();
        }

        return PacienteResposta.de(paciente, false);
    }

    @Transactional(readOnly = true)
    public List<PacienteResposta> listar(boolean apenasInternados) {
        List<Paciente> pacientes = apenasInternados
                ? pacienteRepository.findByDataAltaIsNullOrderByNomeAsc()
                : pacienteRepository.findAll(Sort.by("nome"));
        return pacientes.stream().map(this::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public PacienteResposta buscar(Long id) {
        return paraResposta(buscarEntidade(id));
    }

    @Transactional
    public PacienteResposta darAlta(Long id) {
        Paciente paciente = buscarEntidade(id);
        if (!paciente.estaInternado()) {
            throw new PacienteJaTeveAltaExcecao("Paciente já recebeu alta.");
        }
        paciente.darAlta(LocalDateTime.now());
        return paraResposta(paciente);
    }

    private Paciente buscarEntidade(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new PacienteNaoEncontradoExcecao(id));
    }

    // Febre = o último sinal vital registrado está com 37,8 ou mais. Quem teve alta não é destacado.
    private PacienteResposta paraResposta(Paciente paciente) {
        boolean febre = paciente.estaInternado()
                && sinalVitalRepository.findFirstByPacienteIdOrderByDataHoraDesc(paciente.getId())
                .map(SinalVital::isFebre)
                .orElse(false);
        return PacienteResposta.de(paciente, febre);
    }
}