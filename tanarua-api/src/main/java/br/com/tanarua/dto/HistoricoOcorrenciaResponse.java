package br.com.tanarua.dto;

import br.com.tanarua.domain.entity.HistoricoOcorrencia;
import br.com.tanarua.domain.enums.StatusOcorrencia;
import java.time.LocalDateTime;

public record HistoricoOcorrenciaResponse(
        Long id,
        StatusOcorrencia statusAnterior,
        StatusOcorrencia statusNovo,
        String observacao,
        String autorNome,
        LocalDateTime dataHora
) {
    public static HistoricoOcorrenciaResponse fromEntity(HistoricoOcorrencia h) {
        return new HistoricoOcorrenciaResponse(
                h.getId(),
                h.getStatusAnterior(),
                h.getStatusNovo(),
                h.getObservacao(),
                h.getAutor().getNomeCompleto(),
                h.getDataHora()
        );
    }
}
