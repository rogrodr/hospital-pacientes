package org.hospital.acompanhamento.sinalvital;

import jakarta.validation.Valid;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalRequisicao;
import org.hospital.acompanhamento.sinalvital.dto.SinalVitalResposta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes/{pacienteId}/sinais-vitais")
public class SinalVitalController {

    private final SinalVitalService sinalVitalService;

    public SinalVitalController(SinalVitalService sinalVitalService) {
        this.sinalVitalService = sinalVitalService;
    }

    @PostMapping
    public ResponseEntity<SinalVitalResposta> registrar(@PathVariable Long pacienteId,
                                                        @Valid @RequestBody SinalVitalRequisicao requisicao) {
        SinalVitalResposta criado = sinalVitalService.registrar(pacienteId, requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    public List<SinalVitalResposta> listarHistorico(@PathVariable Long pacienteId) {
        return sinalVitalService.listarHistorico(pacienteId);
    }
}