package br.com.restaurante.controller;

import br.com.restaurante.domain.Categorias;
import br.com.restaurante.domain.Cliente;
import br.com.restaurante.domain.Prato;
import br.com.restaurante.repository.ClienteRepository;
import br.com.restaurante.repository.IngredienteRepository;
import br.com.restaurante.repository.PratoRepository;
import br.com.restaurante.service.PrecoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class CardapioController {

    private final PratoRepository pratoRepository;
    private final PrecoService precoService;
    private final IngredienteRepository ingredienteRepository;
    private final ClienteRepository clienteRepository;

    public CardapioController(PratoRepository pratoRepository, PrecoService precoService,
                              IngredienteRepository ingredienteRepository, ClienteRepository clienteRepository) {
        this.pratoRepository = pratoRepository;
        this.precoService = precoService;
        this.ingredienteRepository = ingredienteRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping("/cardapio")
    public String cardapio(Model model, Authentication authentication,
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

        Cliente cliente = null;
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            cliente = clienteRepository.findById(authentication.getName()).orElse(null);
        }

        boolean aplicarPreferencias = cliente != null && cliente.isAplicarPreferenciasAutomaticamente()
                && !Boolean.TRUE.equals(filtrosManuais);

        boolean fVegano = Boolean.TRUE.equals(vegano) || (aplicarPreferencias && cliente.isVegano());
        boolean fVegetariano = Boolean.TRUE.equals(vegetariano) || (aplicarPreferencias && cliente.isVegetariano());
        boolean fSemGluten = Boolean.TRUE.equals(semGluten) || (aplicarPreferencias && cliente.isCeliaco());
        boolean fSemLactose = Boolean.TRUE.equals(semLactose) || (aplicarPreferencias && cliente.isIntoleranteLactose());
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
        // Preferência automática de celíaco/intolerância é estrita: só mostra pratos com risco cruzado negado.
        // O filtro manual do cardápio mostra candidatos pela receita, sempre acompanhados do aviso de risco desconhecido.
        if (aplicarPreferencias && cliente.isCeliaco()) {
            pratos = pratos.stream().filter(Prato::isSemGluten).collect(Collectors.toList());
        } else if (Boolean.TRUE.equals(semGluten)) {
            pratos = pratos.stream().filter(Prato::isReceitaSemGluten).collect(Collectors.toList());
        }
        if (aplicarPreferencias && cliente.isIntoleranteLactose()) {
            pratos = pratos.stream().filter(Prato::isSemLactose).collect(Collectors.toList());
        } else if (Boolean.TRUE.equals(semLactose)) {
            pratos = pratos.stream().filter(Prato::isReceitaSemLactose).collect(Collectors.toList());
        }
        if (fSemLeite) pratos = pratos.stream().filter(Prato::isSemLeite).collect(Collectors.toList());
        if (fSemOvos) pratos = pratos.stream().filter(Prato::isSemOvos).collect(Collectors.toList());
        if (fSemSoja) pratos = pratos.stream().filter(Prato::isSemSoja).collect(Collectors.toList());
        if (fSemAmendoim) pratos = pratos.stream().filter(Prato::isSemAmendoim).collect(Collectors.toList());
        if (fSemCastanhas) pratos = pratos.stream().filter(Prato::isSemCastanhas).collect(Collectors.toList());
        if (fSemPeixes) pratos = pratos.stream().filter(Prato::isSemPeixes).collect(Collectors.toList());
        if (fSemCrustaceos) pratos = pratos.stream().filter(Prato::isSemCrustaceos).collect(Collectors.toList());
        if (fSemMoluscos) pratos = pratos.stream().filter(Prato::isSemMoluscos).collect(Collectors.toList());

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
        model.addAttribute("preferenciasAutomaticasAtivas", aplicarPreferencias);
        return "cardapio/index";
    }
}
