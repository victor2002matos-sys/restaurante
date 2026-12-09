package br.com.restaurante.controller;

import br.com.restaurante.domain.Pedido;
import br.com.restaurante.service.AvaliacaoClienteService;
import br.com.restaurante.service.RegraNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Avaliação ao finalizar o pedido: o garçom finaliza e a tela abre no aparelho para o cliente
 * dar nota ao atendimento e aos pratos que pediu. Não precisa de conta do cliente.
 */
@Controller
@RequestMapping("/avaliacao/pedido/{id}")
public class AvaliacaoController {

    private final AvaliacaoClienteService avaliacaoService;

    public AvaliacaoController(AvaliacaoClienteService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @GetMapping
    public String formulario(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            Pedido pedido = avaliacaoService.pedidoParaAvaliar(id);
            model.addAttribute("pedido", pedido);
            model.addAttribute("pratos", AvaliacaoClienteService.pratosDoPedido(pedido));
            return "avaliacao/pedido";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/pedidos/" + id;
        }
    }

    @PostMapping
    public String enviar(@PathVariable Long id,
                         @RequestParam(required = false) String nome,
                         @RequestParam(required = false) Integer notaAtendimento,
                         @RequestParam(required = false) String comentario,
                         @RequestParam Map<String, String> parametros,
                         RedirectAttributes redirect) {
        // Notas dos pratos chegam como notaPrato_<id>=<nota>
        Map<Long, Integer> notasPratos = new HashMap<>();
        parametros.forEach((chave, valor) -> {
            if (chave.startsWith("notaPrato_") && valor != null && !valor.isBlank()) {
                try {
                    notasPratos.put(Long.valueOf(chave.substring("notaPrato_".length())), Integer.valueOf(valor));
                } catch (NumberFormatException ignorado) {
                    // valor inválido é ignorado; a nota do prato é opcional
                }
            }
        });
        try {
            avaliacaoService.avaliarPedido(id, nome, notaAtendimento, comentario, notasPratos);
            return "avaliacao/obrigado";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/avaliacao/pedido/" + id;
        }
    }
}
