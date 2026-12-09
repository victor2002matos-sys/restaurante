package br.com.restaurante.controller.admin;

import br.com.restaurante.repository.AvaliacaoClienteRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Gerente consulta as avaliações de pratos e atendimento feitas pelos clientes. */
@Controller
@RequestMapping("/admin/avaliacoes")
public class AvaliacaoAdminController {

    private final AvaliacaoClienteRepository avaliacaoRepository;

    public AvaliacaoAdminController(AvaliacaoClienteRepository avaliacaoRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("avaliacoes", avaliacaoRepository.findAllByOrderByDataHoraDesc());
        model.addAttribute("mediaAtendimento", avaliacaoRepository.mediaAtendimento());
        model.addAttribute("totalAtendimento", avaliacaoRepository.totalAtendimento());
        model.addAttribute("mediasPorPrato", avaliacaoRepository.mediasPorPrato());
        return "admin/avaliacoes";
    }
}
