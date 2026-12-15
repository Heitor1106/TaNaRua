package br.com.tanarua.dto;

import br.com.tanarua.domain.entity.Orgao;

public record OrgaoResponse(
        Long id,
        String nome,
        String sigla
) {
    public static OrgaoResponse fromEntity(Orgao orgao) {
        return new OrgaoResponse(
                orgao.getId(),
                orgao.getNome(),
                orgao.getSigla()
        );
    }
}
