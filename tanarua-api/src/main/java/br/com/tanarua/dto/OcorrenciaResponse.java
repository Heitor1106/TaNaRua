package br.com.tanarua.dto;

import br.com.tanarua.domain.entity.Ocorrencia;
import br.com.tanarua.domain.enums.NivelGravidade;
import br.com.tanarua.domain.enums.StatusOcorrencia;
import java.time.LocalDateTime;
import java.util.List;

public record OcorrenciaResponse(
        Long id,
        String protocolo,
        String descricao,
        NivelGravidade gravidade,
        StatusOcorrencia status,
        Double latitude,
        Double longitude,
        String enderecoTexto,
        String fotoUrl,
        Long cidadaoId,
        String cidadaoNome,
        Long categoriaId,
        String categoriaNome,
        Long orgaoResponsavelId,
        String orgaoResponsavelSigla,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm,
        List<HistoricoOcorrenciaResponse> historico
) {
    public static OcorrenciaResponse fromEntity(Ocorrencia o, List<HistoricoOcorrenciaResponse> historico) {
        return new OcorrenciaResponse(
                o.getId(),
                o.getProtocolo(),
                o.getDescricao(),
                o.getGravidade(),
                o.getStatus(),
                o.getLatitude(),
                o.getLongitude(),
                o.getEnderecoTexto(),
                o.getFotoUrl(),
                o.getCidadao().getId(),
                o.getCidadao().getNomeCompleto(),
                o.getCategoria().getId(),
                o.getCategoria().getNome(),
                o.getOrgaoResponsavel() != null ? o.getOrgaoResponsavel().getId() : null,
                o.getOrgaoResponsavel() != null ? o.getOrgaoResponsavel().getSigla() : null,
                o.getCriadoEm(),
                o.getAtualizadoEm(),
                historico
        );
    }
}
