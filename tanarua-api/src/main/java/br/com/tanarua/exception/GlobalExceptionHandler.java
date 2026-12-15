package br.com.tanarua.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Erros de regra de negócio (ex.: CPF duplicado, senha incorreta) -> HTTP 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> handleRegraNegocio(IllegalArgumentException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResponse body = new ErroResponse(LocalDateTime.now(), status.value(), ex.getMessage());

        return ResponseEntity.status(status).body(body);
    }

    // 2. Erros de validação das anotações @NotBlank, @Email, @Size -> HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Dados inválidos.");

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResponse body = new ErroResponse(LocalDateTime.now(), status.value(), mensagem);

        return ResponseEntity.status(status).body(body);
    }

    // 3. Registro não encontrado no banco (ex.: ocorrência ou categoria inexistente) -> HTTP 404
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErroResponse> handleNaoEncontrado(EntityNotFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ErroResponse body = new ErroResponse(LocalDateTime.now(), status.value(), ex.getMessage());

        return ResponseEntity.status(status).body(body);
    }

    // 4. Usuário sem permissão para a rota (ex.: cidadão tentando ação de gestor) -> HTTP 403
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> handleAcessoNegado(AccessDeniedException ex) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        ErroResponse body = new ErroResponse(
                LocalDateTime.now(),
                status.value(),
                "Você não tem permissão para realizar esta operação."
        );

        return ResponseEntity.status(status).body(body);
    }

    // 5. Fallback para qualquer erro inesperado no servidor -> HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleErroGeral(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErroResponse body = new ErroResponse(
                LocalDateTime.now(),
                status.value(),
                "Erro interno no servidor. Tente novamente mais tarde."
        );

        return ResponseEntity.status(status).body(body);
    }
}