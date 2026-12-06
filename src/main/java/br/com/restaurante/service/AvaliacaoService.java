package br.com.restaurante.service;

import br.com.restaurante.domain.Avaliacao;
import br.com.restaurante.domain.Pedido;
import br.com.restaurante.domain.StatusPedido;
import br.com.restaurante.repository.AvaliacaoRepository;
import br.com.restaurante.repository.PedidoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Avaliação pública do atendimento (RF013, UC-3), sem exigir login do cliente. */
@Service
@Transactional
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final PedidoRepository pedidoRepository;

    public AvaliacaoService(AvaliacaoRepository avaliacaoRepository, PedidoRepository pedidoRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    private void impedirAvaliacaoPorFuncionario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return;
        boolean funcionario = auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_GERENTE") || a.getAuthority().equals("ROLE_GARCOM")
                        || a.getAuthority().equals("ROLE_COZINHEIRO"));
        if (funcionario) throw new RegraNegocioException("Funcionários não podem registrar avaliações.");
    }

    @Transactional(readOnly = true)
    public Pedido validarPedido(Long pedidoId) {
        impedirAvaliacaoPorFuncionario();
        if (pedidoId == null) throw new RegraNegocioException("Informe o número do pedido.");
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RegraNegocioException("Pedido #" + pedidoId + " não encontrado."));
        if (pedido.getStatus() != StatusPedido.FINALIZADO) {
            throw new RegraNegocioException("Só é possível avaliar pedidos finalizados. Status atual: "
                    + pedido.getStatus().getDescricao() + ".");
        }
        if (avaliacaoRepository.existsByPedidoId(pedidoId)) {
            throw new RegraNegocioException("Este pedido já foi avaliado. Obrigado!");
        }
        return pedido;
    }

    public Avaliacao avaliar(Long pedidoId, Integer nota, String comentario) {
        Pedido pedido = validarPedido(pedidoId);
        if (nota == null || nota < 1 || nota > 10) throw new RegraNegocioException("A nota deve estar entre 1 e 10.");
        if (comentario != null && comentario.length() > 500) throw new RegraNegocioException("O comentário pode ter no máximo 500 caracteres.");
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setPedido(pedido);
        avaliacao.setNota(nota);
        avaliacao.setComentario(comentario == null || comentario.isBlank() ? null : comentario.trim());
        avaliacao.setDataHora(LocalDateTime.now());
        return avaliacaoRepository.save(avaliacao);
    }
}
