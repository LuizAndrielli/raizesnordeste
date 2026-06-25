package br.com.raizesdonordeste.infrastructure.audit;

import br.com.raizesdonordeste.domain.entity.AuditLog;
import br.com.raizesdonordeste.domain.entity.Usuario;
import br.com.raizesdonordeste.domain.repository.AuditLogRepository;
import br.com.raizesdonordeste.domain.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Registra ações sensíveis do sistema para fins de auditoria (LGPD/RNF04).
 * Exemplos de ações: CRIAR_PEDIDO, CANCELAR_PEDIDO, ATUALIZAR_STATUS,
 * LOGIN_SUCESSO, LOGIN_FALHA, MOVIMENTAR_ESTOQUE.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UsuarioRepository  usuarioRepository;

    public AuditService(AuditLogRepository auditLogRepository,
                        UsuarioRepository usuarioRepository) {
        this.auditLogRepository = auditLogRepository;
        this.usuarioRepository  = usuarioRepository;
    }

    public void registrar(String acao, String entidade, UUID entidadeId, String payload) {
        Usuario usuario = obterUsuarioAutenticado();

        AuditLog log = AuditLog.builder()
                .usuario(usuario)
                .acao(acao)
                .entidade(entidade)
                .entidadeId(entidadeId)
                .payload(payload)
                .build();

        auditLogRepository.save(log);
    }

    private Usuario obterUsuarioAutenticado() {
        try {
            String email = SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getName();
            return usuarioRepository.findByEmail(email).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}
