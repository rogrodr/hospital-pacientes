package org.hospital.acompanhamento.paciente;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacienteTest {

    @Test
    void deveCalcularIdadeQuandoJaFezAniversarioNoAno() {
        Paciente paciente = new Paciente();
        paciente.setDataNascimento(LocalDate.now().minusYears(30).minusDays(1));

        assertEquals(30, paciente.calcularIdade());
    }

    @Test
    void naoDeveContarAnoQuandoAniversarioAindaNaoChegou() {
        Paciente paciente = new Paciente();
        paciente.setDataNascimento(LocalDate.now().minusYears(30).plusDays(1));

        assertEquals(29, paciente.calcularIdade());
    }

    @Test
    void pacienteNovoEstaInternado() {
        assertTrue(new Paciente().estaInternado());
    }

    @Test
    void darAltaDeveMarcarPacienteComoNaoInternado() {
        Paciente paciente = new Paciente();

        paciente.darAlta(LocalDateTime.now());

        assertFalse(paciente.estaInternado());
        assertNotNull(paciente.getDataAlta());
    }

    @Test
    void naoDeveDarAltaDuasVezes() {
        Paciente paciente = new Paciente();
        paciente.darAlta(LocalDateTime.now());

        assertThrows(IllegalStateException.class, () -> paciente.darAlta(LocalDateTime.now()));
    }
}