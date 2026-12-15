package br.com.tanarua.dto;

import br.com.tanarua.domain.enums.StatusOcorrencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotNull(message = "O novo status é obrigatório.")
        StatusOcorrencia novoStatus,

        @NotBlank(message = "A observação é obrigatória.")
        String observacao
) {}
