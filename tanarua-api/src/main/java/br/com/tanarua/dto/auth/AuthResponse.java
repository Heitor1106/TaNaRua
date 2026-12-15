package br.com.tanarua.dto.auth;

public record AuthResponse(
        String token,
        Long id,
        String nomeCompleto,
        String email,
        String perfil,
        Long orgaoId
) {}
