package br.com.restaurante;

import br.com.restaurante.domain.AvaliacaoCliente;
import br.com.restaurante.domain.Pedido;
import br.com.restaurante.repository.AvaliacaoClienteRepository;
import br.com.restaurante.domain.StatusPedido;
import br.com.restaurante.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Testa as regras de negócio e casos de uso usando os dados de exemplo. */
@SpringBootTest
@Transactional
class RegrasDeNegocioTest {

    // Dados criados por DadosIniciais
    private static final String GARCOM = "22222222222";

    @Autowired PedidoService pedidoService;
    @Autowired AvaliacaoClienteService avaliacaoClienteService;
    @Autowired AvaliacaoClienteRepository avaliacaoClienteRepository;

    private NovoPedidoForm pedido(int mesa, long pratoId, int quantidade) {
        NovoPedidoForm form = new NovoPedidoForm();
        form.setMesaNumero(mesa);
        form.getQuantidades().put(pratoId, quantidade);
        return form;
    }

    @Test
    void registraPedidoComStatusAguardandoPreparoECalculaTotal() {
        // Prato 1 = Bruschetta al pomodoro (R$ 28,00, sem promoção)
        Pedido p = pedidoService.registrar(pedido(1, 1L, 2), GARCOM);
        assertThat(p.getStatus()).isEqualTo(StatusPedido.AGUARDANDO_PREPARO);
        assertThat(p.getFuncionario().getCpf()).isEqualTo(GARCOM);
        assertThat(p.getTotal()).isEqualByComparingTo(new BigDecimal("56.00"));
    }

    @Test
    void pedidoPodeSerFeitoSemCliente() {
        Pedido p = pedidoService.registrar(pedido(1, 1L, 1), GARCOM);
        assertThat(p.getCliente()).isNull();
    }

    @Test
    void uc1MesaComPedidoAbertoFicaBloqueada() {
        // A mesa 2 já tem um pedido aguardando preparo nos dados de exemplo
        assertThatThrownBy(() -> pedidoService.registrar(pedido(2, 1L, 1), GARCOM))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já possui um pedido");
    }

    @Test
    void pedidoSemPratosNaoEhAceito() {
        assertThatThrownBy(() -> pedidoService.registrar(pedido(1, 1L, 0), GARCOM))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void statusSegueOFluxoAteFinalizado() {
        Pedido p = pedidoService.registrar(pedido(1, 1L, 1), GARCOM);
        for (int i = 0; i < 4; i++) {
            pedidoService.avancarStatus(p.getId());
        }
        assertThat(p.getStatus()).isEqualTo(StatusPedido.FINALIZADO);
        assertThatThrownBy(() -> pedidoService.avancarStatus(p.getId())).isInstanceOf(RegraNegocioException.class);
    }

    private Pedido pedidoFinalizado() {
        Pedido p = pedidoService.registrar(pedido(1, 1L, 2), GARCOM);
        for (int i = 0; i < 4; i++) pedidoService.avancarStatus(p.getId());
        return p;
    }

    @Test
    void uc3SoAvaliaPedidoFinalizado() {
        Pedido p = pedidoService.registrar(pedido(1, 1L, 1), GARCOM);
        assertThatThrownBy(() -> avaliacaoClienteService.avaliarPedido(p.getId(), null, 9, null, Map.of()))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("finalizados");
    }

    @Test
    void avaliacaoAoFinalizarGuardaAtendimentoEPratosUmaVezSo() {
        Pedido p = pedidoFinalizado();
        List<AvaliacaoCliente> salvas = avaliacaoClienteService.avaliarPedido(p.getId(), "  Ana   Teste ", 9, "Muito bom",
                Map.of(1L, 8));
        assertThat(salvas).hasSize(2);
        assertThat(salvas.get(0).isAtendimento()).isTrue();
        assertThat(salvas.get(0).getNomeCliente()).isEqualTo("Ana Teste");
        assertThat(salvas.get(1).getPrato().getId()).isEqualTo(1L);
        assertThat(avaliacaoClienteRepository.existsByPedidoId(p.getId())).isTrue();
        assertThatThrownBy(() -> avaliacaoClienteService.avaliarPedido(p.getId(), null, 10, null, Map.of()))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("já foi avaliado");
    }

    @Test
    void rn004NotaForaDe1a10EhRecusada() {
        Pedido p = pedidoFinalizado();
        assertThatThrownBy(() -> avaliacaoClienteService.avaliarPedido(p.getId(), null, 11, null, Map.of()))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("1 a 10");
        assertThatThrownBy(() -> avaliacaoClienteService.avaliarPedido(p.getId(), null, 8, null, Map.of(1L, 0)))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("1 a 10");
    }
}
