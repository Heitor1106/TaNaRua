package br.com.tanarua.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Informe o e-mail ou CPF")
        String login,

        @NotBlank(message = "Informe a senha")
        String senha
) {}
