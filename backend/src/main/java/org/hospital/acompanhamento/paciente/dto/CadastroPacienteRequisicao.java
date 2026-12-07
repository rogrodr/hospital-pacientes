package org.hospital.acompanhamento.paciente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record CadastroPacienteRequisicao(

        @NotBlank(message = "Nome é obrigatório.")
        String nome,

        @NotNull(message = "Data de nascimento é obrigatória.")
        @Past(message = "Data de nascimento deve estar no passado.")
        LocalDate dataNascimento,

        @NotBlank(message = "CPF é obrigatório.")
        @CPF(message = "CPF inválido.")
        String cpf,

        @NotBlank(message = "CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve ter 8 dígitos.")
        String cep,

        @NotBlank(message = "Leito é obrigatório.")
        String leito,

        @NotNull(message = "Data de internação é obrigatória.")
        @PastOrPresent(message = "Data de internação não pode estar no futuro.")
        LocalDate dataInternacao
) {
}