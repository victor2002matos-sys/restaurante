package br.com.restaurante.controller;

import br.com.restaurante.domain.Categorias;
import br.com.restaurante.domain.Ingrediente;
import br.com.restaurante.domain.Prato;
import br.com.restaurante.repository.IngredienteRepository;
import br.com.restaurante.repository.PratoRepository;
import br.com.restaurante.service.PrecoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class CardapioController {

    private final PratoRepository pratoRepository;
    private final PrecoService precoService;
    private final IngredienteRepository ingredienteRepository;

    public CardapioController(PratoRepository pratoRepository, PrecoService precoService,
                              IngredienteRepository ingredienteRepository) {
        this.pratoRepository = pratoRepository;
        this.precoService = precoService;
        this.ingredienteRepository = ingredienteRepository;
    }

    @GetMapping("/cardapio")
    public String cardapio(Model model,
                           @RequestParam(required = false) String q,
                           @RequestParam(required = false) Boolean vegano,
                           @RequestParam(required = false) Boolean vegetariano,
                           @RequestParam(required = false) Boolean semGluten,
                           @RequestParam(required = false) Boolean semLactose,
                           @RequestParam(required = false) Boolean semLeite,
                           @RequestParam(required = false) Boolean semOvos,
                           @RequestParam(required = false) Boolean semSoja,
                           @RequestParam(required = false) Boolean semAmendoim,
                           @RequestParam(required = false) Boolean semCastanhas,
                           @RequestParam(required = false) Boolean semPeixes,
                           @RequestParam(required = false) Boolean semCrustaceos,
                           @RequestParam(required = false) Boolean semMoluscos,
                           @RequestParam(required = false) Boolean filtrosManuais,
                           @RequestParam(required = false) List<Long> excluirIngredientes) {

        boolean fVegano = Boolean.TRUE.equals(vegano);
        boolean fVegetariano = Boolean.TRUE.equals(vegetariano);
        boolean fSemGluten = Boolean.TRUE.equals(semGluten);
        boolean fSemLactose = Boolean.TRUE.equals(semLactose);
        boolean fSemLeite = Boolean.TRUE.equals(semLeite);
        boolean fSemOvos = Boolean.TRUE.equals(semOvos);
        boolean fSemSoja = Boolean.TRUE.equals(semSoja);
        boolean fSemAmendoim = Boolean.TRUE.equals(semAmendoim);
        boolean fSemCastanhas = Boolean.TRUE.equals(semCastanhas);
        boolean fSemPeixes = Boolean.TRUE.equals(semPeixes);
        boolean fSemCrustaceos = Boolean.TRUE.equals(semCrustaceos);
        boolean fSemMoluscos = Boolean.TRUE.equals(semMoluscos);

        List<Prato> pratos = pratoRepository.findByDisponivelTrueOrderByCategoriaAscNomeAsc();

        if (q != null && !q.isBlank()) {
            String termo = q.trim().toLowerCase(Locale.ROOT);
            pratos = pratos.stream()
                    .filter(p -> (p.getNome() != null && p.getNome().toLowerCase(Locale.ROOT).contains(termo))
                            || (p.getDescricao() != null && p.getDescricao().toLowerCase(Locale.ROOT).contains(termo)))
                    .collect(Collectors.toList());
        }

        // Os filtros são cumulativos: um prato precisa atender a TODOS os filtros selecionados.
        if (fVegano) pratos = pratos.stream().filter(Prato::isVegano).collect(Collectors.toList());
        if (fVegetariano) pratos = pratos.stream().filter(Prato::isVegetariano).collect(Collectors.toList());
        // O filtro do cardápio mostra candidatos pela receita, sempre acompanhados do aviso de risco cruzado.
        if (fSemGluten) pratos = pratos.stream().filter(Prato::isReceitaSemGluten).collect(Collectors.toList());
        if (fSemLactose) pratos = pratos.stream().filter(Prato::isReceitaSemLactose).collect(Collectors.toList());
        // Alergênicos: confere a receita cadastrada (o aviso de contaminação cruzada aparece em cada prato).
        if (fSemLeite) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemLeite);
        if (fSemOvos) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemOvos);
        if (fSemSoja) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemSoja);
        if (fSemAmendoim) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemAmendoim);
        if (fSemCastanhas) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemCastanhas);
        if (fSemPeixes) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemPeixes);
        if (fSemCrustaceos) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemCrustaceos);
        if (fSemMoluscos) pratos = filtrarReceitaSem(pratos, Ingrediente::getContemMoluscos);

        if (excluirIngredientes != null && !excluirIngredientes.isEmpty()) {
            Set<Long> idsExcluidos = Set.copyOf(excluirIngredientes);
            pratos = pratos.stream().filter(p -> p.getIngredientes().stream()
                    .noneMatch(i -> idsExcluidos.contains(i.getId())))
                    .collect(Collectors.toList());
        }

        model.addAttribute("categorias", Categorias.agrupar(pratos));
        model.addAttribute("quantidadeResultados", pratos.size());
        model.addAttribute("precos", precoService.precosAtuais(pratos));
        model.addAttribute("filtroQ", q);
        model.addAttribute("filtroVegano", fVegano);
        model.addAttribute("filtroVegetariano", fVegetariano);
        model.addAttribute("filtroSemGluten", fSemGluten);
        model.addAttribute("filtroSemLactose", fSemLactose);
        model.addAttribute("filtroSemLeite", fSemLeite);
        model.addAttribute("filtroSemOvos", fSemOvos);
        model.addAttribute("filtroSemSoja", fSemSoja);
        model.addAttribute("filtroSemAmendoim", fSemAmendoim);
        model.addAttribute("filtroSemCastanhas", fSemCastanhas);
        model.addAttribute("filtroSemPeixes", fSemPeixes);
        model.addAttribute("filtroSemCrustaceos", fSemCrustaceos);
        model.addAttribute("filtroSemMoluscos", fSemMoluscos);
        model.addAttribute("filtroExcluirIngredientes", excluirIngredientes);
        model.addAttribute("ingredientesDisponiveis", ingredienteRepository.findAllByOrderByNomeAsc());
        return "cardapio/index";
    }

    private static List<Prato> filtrarReceitaSem(List<Prato> pratos, Function<Ingrediente, Boolean> campo) {
        return pratos.stream().filter(p -> p.receitaSem(campo)).collect(Collectors.toList());
    }
}
