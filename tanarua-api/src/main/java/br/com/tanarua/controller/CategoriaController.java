package br.com.tanarua.controller;



import br.com.tanarua.dto.CategoriaResponse;
import br.com.tanarua.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listarTodas() {
        List<CategoriaResponse> lista = categoriaRepository.findAllComOrgaoOrderByIdAsc()
                .stream()
                .map(CategoriaResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(lista);
    }
}
