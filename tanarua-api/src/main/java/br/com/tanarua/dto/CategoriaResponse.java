package br.com.tanarua.dto;

import br.com.tanarua.domain.entity.Categoria;

public record CategoriaResponse(
        Long id,
        String nome,
        Long orgaoPadraoId,
        String orgaoPadraoSigla
) {
    public static CategoriaResponse fromEntity(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getOrgaoPadrao() != null ? categoria.getOrgaoPadrao().getId() : null,
                categoria.getOrgaoPadrao() != null ? categoria.getOrgaoPadrao().getSigla() : null
        );
    }
}
