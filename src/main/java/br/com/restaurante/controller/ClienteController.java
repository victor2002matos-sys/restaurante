package br.com.restaurante.controller;

import br.com.restaurante.domain.Cliente;
import br.com.restaurante.repository.ClienteRepository;
import br.com.restaurante.repository.PedidoRepository;
import br.com.restaurante.repository.PessoaRepository;
import br.com.restaurante.service.ClienteService;
import br.com.restaurante.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final PessoaRepository pessoaRepository;
    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final PasswordEncoder passwordEncoder;

    public ClienteController(ClienteRepository clienteRepository, PessoaRepository pessoaRepository,
                             PedidoRepository pedidoRepository, ClienteService clienteService,
                             PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.pessoaRepository = pessoaRepository;
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.passwordEncoder = passwordEncoder;
    }

    // Área administrativa - listar clientes (garçom/gerente)
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteRepository.findAllByOrderByNomeAsc());
        return "clientes/lista";
    }

    // Área administrativa - novo cliente (garçom/gerente)
    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) String cpf, Model model) {
        Cliente cliente = new Cliente();
        cliente.setCpf(cpf);
        model.addAttribute("cliente", cliente);
        model.addAttribute("novo", true);
        return "clientes/form";
    }

    // Área administrativa - editar cliente (garçom/gerente)
    @GetMapping("/{cpf}/editar")
    public String editar(@PathVariable String cpf, Model model) {
        model.addAttribute("cliente", clienteRepository.findById(cpf).orElseThrow());
        model.addAttribute("novo", false);
        return "clientes/form";
    }

    // Área administrativa - salvar cliente (garçom/gerente)
    @PostMapping
    public String salvar(@RequestParam(defaultValue = "false") boolean novo,
                         @RequestParam(defaultValue = "") String novaSenha,
                         @Valid @ModelAttribute("cliente") Cliente cliente, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (cliente.getCpf() != null) {
            cliente.setCpf(cliente.getCpf().replaceAll("\\D", ""));
        }
        if (novo && !result.hasFieldErrors("cpf") && pessoaRepository.existsById(cliente.getCpf())) {
            result.rejectValue("cpf", "duplicado", "Já existe uma pessoa cadastrada com este CPF.");
        }
        if (novo && novaSenha.length() < 6) {
            model.addAttribute("erroSenha", "A senha deve ter pelo menos 6 caracteres.");
        } else if (!novo && !novaSenha.isEmpty() && novaSenha.length() < 6) {
            model.addAttribute("erroSenha", "A nova senha deve ter pelo menos 6 caracteres.");
        }
        if (result.hasErrors() || model.containsAttribute("erroSenha")) {
            model.addAttribute("novo", novo);
            return "clientes/form";
        }
        if (novo) {
            cliente.setSenha(passwordEncoder.encode(novaSenha));
        } else {
            Cliente existente = clienteRepository.findById(cliente.getCpf()).orElseThrow();
            cliente.setSenha(novaSenha.isBlank() ? existente.getSenha() : passwordEncoder.encode(novaSenha));
        }
        clienteRepository.save(cliente);
        redirect.addFlashAttribute("sucesso", "Cliente " + cliente.getNome() + " salvo com sucesso.");
        return "redirect:/clientes";
    }

    @PostMapping("/{cpf}/excluir")
    public String excluir(@PathVariable String cpf, RedirectAttributes redirect) {
        Cliente cliente = clienteRepository.findById(cpf).orElseThrow();
        if (pedidoRepository.existsByCliente(cliente)) {
            redirect.addFlashAttribute("erro", "Não é possível excluir " + cliente.getNome() + ": há pedidos registrados para este cliente.");
        } else {
            clienteRepository.delete(cliente);
            redirect.addFlashAttribute("sucesso", "Cliente excluído.");
        }
        return "redirect:/clientes";
    }

    // Cadastro público de cliente (página pública)
    @GetMapping("/cadastro")
    public String cadastroPublico(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrarPublico(@RequestParam(defaultValue = "") String confirmarSenha,
                                   @Valid @ModelAttribute("cliente") Cliente cliente, BindingResult result,
                                   RedirectAttributes redirect) {
        if (cliente.getCpf() != null) {
            cliente.setCpf(cliente.getCpf().replaceAll("\\D", ""));
        }
        if (cliente.getSenha() == null || cliente.getSenha().length() < 6) {
            result.rejectValue("senha", "senha.tamanho", "A senha deve ter pelo menos 6 caracteres.");
        } else if (!cliente.getSenha().equals(confirmarSenha)) {
            result.rejectValue("senha", "senha.confirmacao", "As senhas não conferem.");
        }
        if (result.hasErrors()) {
            return "clientes/cadastro";
        }
        try {
            clienteService.cadastrarPublico(cliente);
            redirect.addFlashAttribute("sucesso", "Cadastro realizado com sucesso!");
            return "redirect:/login";
        } catch (RegraNegocioException e) {
            result.rejectValue("cpf", "error.cliente", e.getMessage());
            return "clientes/cadastro";
        }
    }

    // Perfil do cliente logado
    @GetMapping("/perfil")
    public String perfil(Authentication auth, Model model) {
        String cpf = auth.getName();
        Cliente cliente = clienteRepository.findById(cpf)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
        model.addAttribute("cliente", cliente);
        return "clientes/perfil";
    }

    @PostMapping("/perfil")
    public String atualizarPerfil(Authentication auth, @Valid @ModelAttribute("cliente") Cliente cliente,
                                  BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "clientes/perfil";
        }
        try {
            String cpf = auth.getName();
            clienteService.atualizarPerfil(cpf, cliente);
            redirect.addFlashAttribute("sucesso", "Perfil atualizado com sucesso.");
            return "redirect:/clientes/perfil";
        } catch (RegraNegocioException e) {
            result.rejectValue("cpf", "error.cliente", e.getMessage());
            return "clientes/perfil";
        }
    }

    // Alterar senha do cliente
    @PostMapping("/perfil/senha")
    public String alterarSenha(Authentication auth,
                               @RequestParam String senhaAtual,
                               @RequestParam String novaSenha,
                               @RequestParam String confirmarSenha,
                               RedirectAttributes redirect) {
        try {
            String cpf = auth.getName();
            clienteService.alterarSenha(cpf, senhaAtual, novaSenha, confirmarSenha);
            redirect.addFlashAttribute("sucesso", "Senha alterada com sucesso.");
            return "redirect:/clientes/perfil";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/clientes/perfil";
        }
    }
}