package br.com.restaurante.controller.admin;

import br.com.restaurante.domain.Ingrediente;
import br.com.restaurante.repository.IngredienteRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ingredientes")
public class IngredienteAdminController {

    private final IngredienteRepository ingredienteRepository;

    public IngredienteAdminController(IngredienteRepository ingredienteRepository) {
        this.ingredienteRepository = ingredienteRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ingredientes", ingredienteRepository.findAllByOrderByNomeAsc());
        return "admin/ingredientes";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("ingrediente", new Ingrediente());
        return "admin/ingredientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("ingrediente", ingredienteRepository.findById(id).orElseThrow());
        return "admin/ingredientes/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("ingrediente") Ingrediente ingrediente,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        String nome = ingrediente.getNome() == null ? "" : ingrediente.getNome().trim();
        ingrediente.setNome(nome);
        boolean duplicado = ingrediente.getId() == null
                ? ingredienteRepository.existsByNomeIgnoreCase(nome)
                : ingredienteRepository.existsByNomeIgnoreCaseAndIdNot(nome, ingrediente.getId());
        if (duplicado) result.rejectValue("nome", "duplicado", "Já existe um ingrediente com esse nome.");
        if (result.hasErrors()) {
            return "admin/ingredientes/form";
        }
        ingredienteRepository.save(ingrediente);
        redirect.addFlashAttribute("sucesso", "Classificação do ingrediente salva. Campos desconhecidos continuam sem confirmação.");
        return "redirect:/admin/ingredientes";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            ingredienteRepository.deleteById(id);
            ingredienteRepository.flush();
            redirect.addFlashAttribute("sucesso", "Ingrediente excluído.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("erro", "Não é possível excluir: o ingrediente está associado a algum prato.");
        }
        return "redirect:/admin/ingredientes";
    }
}
