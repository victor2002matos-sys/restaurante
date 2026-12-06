package br.com.restaurante.controller;

import br.com.restaurante.service.RecuperacaoSenhaService;
import br.com.restaurante.service.RegraNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recuperacao")
public class RecuperacaoSenhaController {

    private final RecuperacaoSenhaService recuperacaoService;

    public RecuperacaoSenhaController(RecuperacaoSenhaService recuperacaoService) {
        this.recuperacaoService = recuperacaoService;
    }

    // Página para solicitar recuperação (CPF)
    @GetMapping
    public String solicitar(Model model) {
        return "recuperacao/solicitar";
    }

    @PostMapping
    public String processarSolicitacao(@RequestParam String cpf, RedirectAttributes redirect) {
        cpf = cpf.replaceAll("\\D", "");
        recuperacaoService.solicitarRecuperacao(cpf);
        redirect.addFlashAttribute("sucesso", "recuperacao.solicitar.sucesso");
        return "redirect:/recuperacao";
    }

    // Página para redefinir senha (token)
    @GetMapping("/redefinir")
    public String redefinir(@RequestParam String token, Model model, RedirectAttributes redirect) {
        if (!recuperacaoService.isTokenValido(token)) {
            redirect.addFlashAttribute("erro", "recuperacao.token.invalido");
            return "redirect:/recuperacao";
        }
        model.addAttribute("token", token);
        return "recuperacao/redefinir";
    }

    @PostMapping("/redefinir")
    public String processarRedefinicao(@RequestParam String token,
                                        @RequestParam String novaSenha,
                                        @RequestParam String confirmarSenha,
                                        RedirectAttributes redirect) {
        try {
            recuperacaoService.redefinirSenha(token, novaSenha, confirmarSenha);
            redirect.addFlashAttribute("sucesso", "recuperacao.redefinir.sucesso");
            return "redirect:/login";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/recuperacao/redefinir?token=" + token;
        }
    }
}