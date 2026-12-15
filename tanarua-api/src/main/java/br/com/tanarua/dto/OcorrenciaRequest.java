package br.com.tanarua.dto;

import br.com.tanarua.domain.enums.NivelGravidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OcorrenciaRequest(
        @NotBlank(message = "A descrição é obrigatória.")
        String descricao,

        @NotNull(message = "O nível de gravidade é obrigatório.")
        NivelGravidade gravidade,

        @NotNull(message = "A latitude é obrigatória.")
        Double latitude,

        @NotNull(message = "A longitude é obrigatória.")
        Double longitude,

        @NotBlank(message = "O endereço é obrigatório.")
        String enderecoTexto,

        String fotoUrl,

        @NotNull(message = "A categoria é obrigatória.")
        Long categoriaId
) {}
