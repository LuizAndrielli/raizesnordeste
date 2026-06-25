package br.com.raizesdonordeste.api.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Tratamento global e padronizado de exceções da API.
 * Todas as respostas de erro seguem o mesmo formato JSON (RNF padrão de erro).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorDetail(String field, String issue) {}
    public record ErrorResponse(String error, String message,
                                 List<ErrorDetail> details,
                                 String timestamp, String path,
                                 int status) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<ErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new ErrorDetail(f.getField(), f.getDefaultMessage()))
                .toList();

        return build(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDACAO_INVALIDA",
                "Um ou mais campos inválidos", details, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {

        String code = ex.getMessage();
        HttpStatus status = HttpStatus.BAD_REQUEST;

        if (code.contains("NAO_ENCONTRADO")) status = HttpStatus.NOT_FOUND;
        if (code.contains("CREDENCIAIS_INVALIDAS")) status = HttpStatus.UNAUTHORIZED;
        if (code.contains("EMAIL_JA_CADASTRADO")) status = HttpStatus.CONFLICT;

        String message = mensagemAmigavel(code);
        return build(status, code, message, List.of(), request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            IllegalStateException ex, HttpServletRequest request) {

        String code = ex.getMessage();
        HttpStatus status = HttpStatus.CONFLICT;

        String campo = null;
        String issue = null;

        if (code.startsWith("ESTOQUE_INSUFICIENTE:")) {
            String[] partes = code.split(":");
            campo = "itens[produtoId=" + (partes.length > 1 ? partes[1] : "?") + "].quantidade";
            issue = partes.length > 2 ? partes[2] : "Quantidade insuficiente";
        }

        List<ErrorDetail> details = campo != null
                ? List.of(new ErrorDetail(campo, issue))
                : List.of();

        return build(status, "ESTOQUE_INSUFICIENTE",
                "Não há quantidade suficiente para um ou mais itens.", details, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                "Você não tem permissão para acessar este recurso.", List.of(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuth(
            AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO",
                "Token ausente ou inválido.", List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO",
                "Ocorreu um erro interno no servidor.", List.of(), request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error,
                                                  String message, List<ErrorDetail> details,
                                                  HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(
                error, message, details,
                LocalDateTime.now().toString(),
                request.getRequestURI(),
                status.value()
        ));
    }

    private String mensagemAmigavel(String code) {
        return switch (code) {
            case "CREDENCIAIS_INVALIDAS"   -> "E-mail ou senha inválidos.";
            case "EMAIL_JA_CADASTRADO"     -> "Este e-mail já está cadastrado.";
            case "UNIDADE_NAO_ENCONTRADA"  -> "Unidade não encontrada.";
            case "PRODUTO_NAO_ENCONTRADO"  -> "Produto não encontrado.";
            case "PEDIDO_NAO_ENCONTRADO"   -> "Pedido não encontrado.";
            case "CLIENTE_NAO_ENCONTRADO"  -> "Cliente não encontrado.";
            case "FIDELIDADE_NAO_ENCONTRADA" -> "Programa de fidelidade não encontrado para este cliente.";
            default -> code;
        };
    }
}
