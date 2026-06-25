package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.application.service.AuthService;
import br.com.raizesdonordeste.application.service.AuthService.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Autenticação e cadastro de usuários")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequestDTO(
            @NotBlank @Email String email,
            @NotBlank String senha) {}

    public record CadastroRequestDTO(
            @NotBlank @Size(min = 3, max = 150) String nome,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String senha,
            @NotNull br.com.raizesdonordeste.domain.enums.PerfilUsuario perfil,
            boolean consentimentoLgpd) {}

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário", description = "Retorna token JWT para uso nos endpoints protegidos")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequestDTO dto) {
        LoginResponse response = authService.login(new LoginRequest(dto.email(), dto.senha()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cadastro")
    @Operation(summary = "Cadastrar novo usuário")
    public ResponseEntity<Void> cadastrar(@RequestBody @Valid CadastroRequestDTO dto) {
        authService.cadastrar(new CadastroRequest(
                dto.nome(), dto.email(), dto.senha(),
                dto.perfil(), dto.consentimentoLgpd()));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
