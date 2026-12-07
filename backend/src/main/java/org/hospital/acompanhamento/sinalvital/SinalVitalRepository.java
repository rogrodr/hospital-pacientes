package org.hospital.acompanhamento.sinalvital;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SinalVitalRepository extends JpaRepository<SinalVital, Long> {

    List<SinalVital> findByPacienteIdOrderByDataHoraDesc(Long pacienteId);

    Optional<SinalVital> findFirstByPacienteIdOrderByDataHoraDesc(Long pacienteId);
}