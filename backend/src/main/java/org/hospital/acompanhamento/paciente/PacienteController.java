package org.hospital.acompanhamento.paciente;

import jakarta.validation.Valid;
import org.hospital.acompanhamento.paciente.dto.CadastroPacienteRequisicao;
import org.hospital.acompanhamento.paciente.dto.PacienteResposta;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @PostMapping
    public ResponseEntity<PacienteResposta> cadastrar(@Valid @RequestBody CadastroPacienteRequisicao requisicao) {
        PacienteResposta criado = pacienteService.cadastrar(requisicao);
        return ResponseEntity.created(URI.create("/api/pacientes/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<PacienteResposta> listar(@RequestParam(defaultValue = "true") boolean internados) {
        return pacienteService.listar(internados);
    }

    @GetMapping("/{id}")
    public PacienteResposta buscar(@PathVariable Long id) {
        return pacienteService.buscar(id);
    }

    @PostMapping("/{id}/alta")
    public PacienteResposta darAlta(@PathVariable Long id) {
        return pacienteService.darAlta(id);
    }
}