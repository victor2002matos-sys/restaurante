package br.com.restaurante.service;

import br.com.restaurante.domain.AvaliacaoCliente;
import br.com.restaurante.domain.ItemPedido;
import br.com.restaurante.domain.Pedido;
import br.com.restaurante.domain.Prato;
import br.com.restaurante.domain.StatusPedido;
import br.com.restaurante.repository.AvaliacaoClienteRepository;
import br.com.restaurante.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Avaliação feita pelo cliente ao finalizar o pedido, sem conta: nota do atendimento
 * (obrigatória) e, se quiser, nota de cada prato do pedido. Fica guardada para a gerência.
 */
@Service
@Transactional
public class AvaliacaoClienteService {

    private final AvaliacaoClienteRepository avaliacaoRepository;
    private final PedidoRepository pedidoRepository;

    public AvaliacaoClienteService(AvaliacaoClienteRepository avaliacaoRepository, PedidoRepository pedidoRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    /** Confere se o pedido pode ser avaliado: precisa estar finalizado e ainda sem avaliação. */
    @Transactional(readOnly = true)
    public Pedido pedidoParaAvaliar(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RegraNegocioException("Pedido #" + pedidoId + " não encontrado."));
        if (pedido.getStatus() != StatusPedido.FINALIZADO) {
            throw new RegraNegocioException("Só é possível avaliar pedidos finalizados.");
        }
        if (avaliacaoRepository.existsByPedidoId(pedidoId)) {
            throw new RegraNegocioException("Este pedido já foi avaliado. Obrigado!");
        }
        return pedido;
    }

    /** Pratos distintos do pedido, na ordem em que aparecem. */
    public static List<Prato> pratosDoPedido(Pedido pedido) {
        Map<Long, Prato> pratos = new LinkedHashMap<>();
        for (ItemPedido item : pedido.getItens()) pratos.putIfAbsent(item.getPrato().getId(), item.getPrato());
        return new ArrayList<>(pratos.values());
    }

    public List<AvaliacaoCliente> avaliarPedido(Long pedidoId, String nomeCliente, Integer notaAtendimento,
                                                String comentario, Map<Long, Integer> notasPratos) {
        Pedido pedido = pedidoParaAvaliar(pedidoId);
        String nome = nomeCliente == null ? "" : nomeCliente.trim().replaceAll("\\s+", " ");
        if (nome.length() > 60) throw new RegraNegocioException("O nome pode ter no máximo 60 caracteres.");
        if (comentario != null && comentario.length() > 500) {
            throw new RegraNegocioException("O comentário pode ter no máximo 500 caracteres.");
        }
        validarNota(notaAtendimento, "Dê uma nota de 1 a 10 para o atendimento.");

        List<AvaliacaoCliente> salvas = new ArrayList<>();
        salvas.add(nova(pedido, null, nome, notaAtendimento, comentario));
        for (Prato prato : pratosDoPedido(pedido)) {
            Integer nota = notasPratos == null ? null : notasPratos.get(prato.getId());
            if (nota == null) continue; // nota do prato é opcional
            validarNota(nota, "A nota de cada prato deve ser de 1 a 10.");
            salvas.add(nova(pedido, prato, nome, nota, null));
        }
        return avaliacaoRepository.saveAll(salvas);
    }

    private static void validarNota(Integer nota, String mensagem) {
        if (nota == null || nota < 1 || nota > 10) throw new RegraNegocioException(mensagem);
    }

    private static AvaliacaoCliente nova(Pedido pedido, Prato prato, String nome, int nota, String comentario) {
        AvaliacaoCliente a = new AvaliacaoCliente();
        a.setPedido(pedido);
        a.setPrato(prato);
        a.setNomeCliente(nome.isEmpty() ? null : nome);
        a.setNota(nota);
        a.setComentario(comentario == null || comentario.isBlank() ? null : comentario.trim());
        a.setDataHora(LocalDateTime.now());
        return a;
    }
}
