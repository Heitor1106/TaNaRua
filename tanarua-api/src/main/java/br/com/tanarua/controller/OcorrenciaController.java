package br.com.tanarua.controller;

import br.com.tanarua.dto.AtualizarStatusRequest;
import br.com.tanarua.dto.OcorrenciaRequest;
import br.com.tanarua.dto.OcorrenciaResponse;
import br.com.tanarua.service.OcorrenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    @PostMapping
    public ResponseEntity<OcorrenciaResponse> criar(@Valid @RequestBody OcorrenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ocorrenciaService.criar(request));
    }


    @GetMapping("/minhas")
    public ResponseEntity<List<OcorrenciaResponse>> listarMinhas() {
        return ResponseEntity.ok(ocorrenciaService.listarMinhas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OcorrenciaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ocorrenciaService.buscarPorId(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OcorrenciaResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request) {
        return ResponseEntity.ok(ocorrenciaService.atualizarStatus(id, request));
    }
}