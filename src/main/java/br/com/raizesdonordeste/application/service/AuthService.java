package br.com.raizesdonordeste.application.service;

import br.com.raizesdonordeste.domain.entity.Fidelidade;
import br.com.raizesdonordeste.domain.entity.Usuario;
import br.com.raizesdonordeste.domain.enums.PerfilUsuario;
import br.com.raizesdonordeste.domain.repository.FidelidadeRepository;
import br.com.raizesdonordeste.domain.repository.UsuarioRepository;
import br.com.raizesdonordeste.infrastructure.audit.AuditService;
import br.com.raizesdonordeste.infrastructure.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de autenticação: login e cadastro de usuários.
 * Senhas são armazenadas com BCrypt (RNF01 - segurança).
 */
@Service
public class AuthService {

    private final UsuarioRepository    usuarioRepository;
    private final FidelidadeRepository fidelidadeRepository;
    private final PasswordEncoder      passwordEncoder;
    private final JwtTokenProvider     jwtTokenProvider;
    private final AuditService         auditService;

    public AuthService(UsuarioRepository usuarioRepository,
                       FidelidadeRepository fidelidadeRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       AuditService auditService) {
        this.usuarioRepository    = usuarioRepository;
        this.fidelidadeRepository = fidelidadeRepository;
        this.passwordEncoder      = passwordEncoder;
        this.jwtTokenProvider     = jwtTokenProvider;
        this.auditService         = auditService;
    }

    public record LoginRequest(String email, String senha) {}
    public record LoginResponse(String accessToken, String tokenType, long expiresIn,
                                String nome, String email, String perfil) {}
    public record CadastroRequest(String nome, String email, String senha,
                                  PerfilUsuario perfil, boolean consentimentoLgpd) {}

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("CREDENCIAIS_INVALIDAS"));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            auditService.registrar("LOGIN_FALHA", "USUARIO", usuario.getId(),
                    "{\"email\":\"" + request.email() + "\"}");
            throw new IllegalArgumentException("CREDENCIAIS_INVALIDAS");
        }

        String token = jwtTokenProvider.gerarToken(usuario.getEmail(), usuario.getPerfil().name());
        auditService.registrar("LOGIN_SUCESSO", "USUARIO", usuario.getId(), null);

        return new LoginResponse(token, "Bearer", 86400L,
                usuario.getNome(), usuario.getEmail(), usuario.getPerfil().name());
    }

    @Transactional
    public Usuario cadastrar(CadastroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("EMAIL_JA_CADASTRADO");
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senhaHash(passwordEncoder.encode(request.senha()))
                .perfil(request.perfil() != null ? request.perfil() : PerfilUsuario.CLIENTE)
                .consentimentoLgpd(request.consentimentoLgpd())
                .build();

        usuario = usuarioRepository.save(usuario);

        // Se cliente com consentimento, cria registro de fidelidade
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE && usuario.isConsentimentoLgpd()) {
            Fidelidade fidelidade = Fidelidade.builder()
                    .cliente(usuario)
                    .pontosSaldo(0)
                    .build();
            fidelidadeRepository.save(fidelidade);
        }

        auditService.registrar("CADASTRO_USUARIO", "USUARIO", usuario.getId(),
                "{\"email\":\"" + usuario.getEmail() + "\",\"perfil\":\"" + usuario.getPerfil() + "\"}");

        return usuario;
    }
}
