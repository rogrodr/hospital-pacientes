package org.hospital.acompanhamento.paciente.dto;

import org.hospital.acompanhamento.paciente.Paciente;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PacienteResposta(
        Long id,
        String nome,
        LocalDate dataNascimento,
        int idade,
        String cpf,
        String cep,
        String logradouro,
        String bairro,
        String cidade,
        String uf,
        String leito,
        LocalDate dataInternacao,
        LocalDateTime dataAlta,
        boolean internado,
        boolean febre
) {

    public static PacienteResposta de(Paciente paciente, boolean febre) {
        return new PacienteResposta(
                paciente.getId(),
                paciente.getNome(),
                paciente.getDataNascimento(),
                paciente.calcularIdade(),
                paciente.getCpf(),
                paciente.getCep(),
                paciente.getLogradouro(),
                paciente.getBairro(),
                paciente.getCidade(),
                paciente.getUf(),
                paciente.getLeito(),
                paciente.getDataInternacao(),
                paciente.getDataAlta(),
                paciente.estaInternado(),
                febre
        );
    }
}