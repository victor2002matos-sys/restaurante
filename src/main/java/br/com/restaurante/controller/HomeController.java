package br.com.restaurante.controller;

import br.com.restaurante.domain.StatusPedido;
import br.com.restaurante.repository.*;
import br.com.restaurante.service.PrecoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.EnumSet;
import java.util.List;

@Controller
public class HomeController {

    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final PratoRepository pratoRepository;
    private final ClienteRepository clienteRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final PrecoService precoService;

    public HomeController(PedidoRepository pedidoRepository, MesaRepository mesaRepository,
                          PratoRepository pratoRepository, ClienteRepository clienteRepository,
                          AvaliacaoRepository avaliacaoRepository, PrecoService precoService) {
        this.pedidoRepository = pedidoRepository;
        this.mesaRepository = mesaRepository;
        this.pratoRepository = pratoRepository;
        this.clienteRepository = clienteRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.precoService = precoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<br.com.restaurante.domain.Prato> destaques = pratoRepository
                .findByDisponivelTrueAndPrecoPendenteFalseOrderByCategoriaAscNomeAsc().stream().limit(3).toList();
        model.addAttribute("pratosDestaque", destaques);
        model.addAttribute("precosDestaque", precoService.precosAtuais(destaques));
        return "index";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/painel")
    public String painel(Authentication auth, Model model) {
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_GERENTE"))) return "redirect:/painel/gerente";
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_GARCOM"))) return "redirect:/painel/garcom";
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_COZINHEIRO"))) return "redirect:/cozinha";
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CLIENTE"))) return "redirect:/clientes/perfil";
        return "redirect:/";
    }

    @GetMapping("/painel/gerente")
    public String painelGerente(Model model) {
        var abertos = EnumSet.of(StatusPedido.AGUARDANDO_PREPARO, StatusPedido.EM_PREPARO,
                StatusPedido.PRONTO, StatusPedido.ENTREGUE);
        var pedidosAbertos = pedidoRepository.findByStatusInOrderByDataHoraAsc(abertos);
        model.addAttribute("pedidosAbertos", pedidosAbertos);
        model.addAttribute("totalMesas", mesaRepository.count());
        model.addAttribute("mesasOcupadas", pedidosAbertos.stream().map(p -> p.getMesa().getNumero()).distinct().count());
        model.addAttribute("totalPratos", pratoRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("mediaAvaliacoes", avaliacaoRepository.mediaNotas());
        return "painel";
    }

    @GetMapping("/painel/garcom")
    public String painelGarcom(Model model) {
        var abertos = EnumSet.of(StatusPedido.AGUARDANDO_PREPARO, StatusPedido.EM_PREPARO,
                StatusPedido.PRONTO, StatusPedido.ENTREGUE);
        var pedidosAbertos = pedidoRepository.findByStatusInOrderByDataHoraAsc(abertos);
        model.addAttribute("pedidosAbertos", pedidosAbertos);
        model.addAttribute("totalMesas", mesaRepository.count());
        model.addAttribute("mesasOcupadas", pedidosAbertos.stream().map(p -> p.getMesa().getNumero()).distinct().count());
        model.addAttribute("totalPratos", pratoRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("mediaAvaliacoes", avaliacaoRepository.mediaNotas());
        return "painel";
    }
}
