package br.com.tanarua.controller;

import br.com.tanarua.dto.OrgaoResponse;
import br.com.tanarua.repository.OrgaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orgaos")
@RequiredArgsConstructor
public class OrgaoController {

    private final OrgaoRepository orgaoRepository;

    @GetMapping
    public ResponseEntity<List<OrgaoResponse>> listarAtivos() {
        List<OrgaoResponse> lista = orgaoRepository.findByAtivoTrueOrderBySiglaAsc()
                .stream()
                .map(OrgaoResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(lista);
    }
}
