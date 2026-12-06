package br.com.restaurante.config;

import br.com.restaurante.domain.Categorias;
import br.com.restaurante.domain.Ingrediente;
import br.com.restaurante.domain.Prato;
import br.com.restaurante.repository.IngredienteRepository;
import br.com.restaurante.repository.PratoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Complementa o cardápio de demonstração uma única vez, sem apagar nem substituir dados existentes.
 * Classificações ausentes só são preenchidas para ingredientes simples cuja composição é conhecida.
 * O risco de contaminação cruzada permanece desconhecido até confirmação explícita da cozinha.
 */
@Component
@Order(2)
public class CatalogoComplementarRunner implements CommandLineRunner {

    private static final String VERSAO = "2026-12-02-catalogo-complementar-v1";

    private final IngredienteRepository ingredienteRepository;
    private final PratoRepository pratoRepository;
    private final JdbcTemplate jdbcTemplate;

    public CatalogoComplementarRunner(IngredienteRepository ingredienteRepository,
                                      PratoRepository pratoRepository,
                                      JdbcTemplate jdbcTemplate) {
        this.ingredienteRepository = ingredienteRepository;
        this.pratoRepository = pratoRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS ohmelete_schema_migration (version VARCHAR(100) PRIMARY KEY, applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        Long aplicada = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ohmelete_schema_migration WHERE version = ?", Long.class, VERSAO);
        if (aplicada != null && aplicada > 0L) {
            return;
        }

        Map<String, Spec> specs = especificacoes();
        Map<String, Ingrediente> ingredientes = new LinkedHashMap<>();
        for (Map.Entry<String, Spec> entry : specs.entrySet()) {
            Ingrediente ingrediente = ingredienteRepository.findByNomeIgnoreCase(entry.getKey()).orElse(null);
            if (ingrediente == null) {
                ingrediente = new Ingrediente(entry.getKey());
                aplicarTudo(ingrediente, entry.getValue());
                ingrediente = ingredienteRepository.save(ingrediente);
            } else {
                preencherDesconhecidos(ingrediente, entry.getValue());
                ingrediente = ingredienteRepository.save(ingrediente);
            }
            ingredientes.put(entry.getKey(), ingrediente);
        }

        // Entradas
        prato(ingredientes, "Salada caprese", "Tomate, muçarela, manjericão fresco e azeite.", Categorias.ENTRADAS, "36.00",
                "Tomate", "Queijo muçarela vegetariano", "Manjericão", "Azeite");
        prato(ingredientes, "Salada verde da casa", "Mix de folhas, pepino, tomate e vinagrete de limão siciliano.", Categorias.ENTRADAS, "29.00",
                "Alface", "Rúcula", "Pepino", "Tomate", "Limão siciliano", "Azeite");
        prato(ingredientes, "Polenta crocante com alecrim", "Palitos de polenta dourados, azeite e alecrim fresco.", Categorias.ENTRADAS, "27.00",
                "Fubá de milho", "Azeite", "Alecrim", "Sal");
        prato(ingredientes, "Cogumelos salteados no alho", "Cogumelos frescos salteados com alho, salsinha e azeite.", Categorias.ENTRADAS, "34.00",
                "Cogumelos frescos", "Alho", "Salsinha", "Azeite", "Sal");
        prato(ingredientes, "Ceviche de peixe branco", "Peixe branco marinado no limão, cebola roxa, coentro e pimenta.", Categorias.ENTRADAS, "42.00",
                "Peixe branco", "Limão siciliano", "Cebola roxa", "Coentro", "Pimenta dedo-de-moça", "Sal");
        prato(ingredientes, "Homus de grão-de-bico", "Pasta cremosa de grão-de-bico, alho, limão e azeite.", Categorias.ENTRADAS, "25.00",
                "Grão-de-bico", "Alho", "Limão siciliano", "Azeite", "Sal");
        prato(ingredientes, "Creme de abóbora assada", "Abóbora assada e batida com cebola, alho e azeite.", Categorias.ENTRADAS, "26.00",
                "Abóbora", "Cebola", "Alho", "Azeite", "Água", "Sal");
        prato(ingredientes, "Crostini de tomate e manjericão", "Pão italiano tostado com tomate fresco, alho e manjericão.", Categorias.ENTRADAS, "24.00",
                "Pão italiano", "Tomate", "Alho", "Manjericão", "Azeite");

        // Pratos principais
        prato(ingredientes, "Risoto vegano de cogumelos", "Arroz arbóreo cremoso com cogumelos, cebola, alho e ervas.", Categorias.PRATOS_PRINCIPAIS, "49.00",
                "Arroz arbóreo", "Cogumelos frescos", "Cebola", "Alho", "Azeite", "Salsinha", "Sal");
        prato(ingredientes, "Penne all'arrabbiata", "Penne ao molho de tomate, alho, azeite e pimenta.", Categorias.PRATOS_PRINCIPAIS, "43.00",
                "Penne seco", "Tomate", "Alho", "Pimenta dedo-de-moça", "Azeite", "Sal");
        prato(ingredientes, "Nhoque de batata ao sugo", "Nhoque de batata sem ovos com molho rústico de tomate e manjericão.", Categorias.PRATOS_PRINCIPAIS, "46.00",
                "Nhoque de batata sem ovos", "Tomate", "Alho", "Manjericão", "Azeite");
        prato(ingredientes, "Frango grelhado com arroz e brócolis", "Peito de frango grelhado, arroz branco e brócolis no azeite.", Categorias.PRATOS_PRINCIPAIS, "52.00",
                "Frango", "Arroz", "Brócolis", "Azeite", "Limão siciliano", "Sal");
        prato(ingredientes, "Salmão grelhado com legumes", "Filé de salmão grelhado com abobrinha, cenoura e limão.", Categorias.PRATOS_PRINCIPAIS, "74.00",
                "Salmão", "Abobrinha", "Cenoura", "Azeite", "Limão siciliano", "Sal");
        prato(ingredientes, "Linguine ai frutti di mare", "Massa de trigo com camarões, lula, mexilhões, tomate e alho.", Categorias.PRATOS_PRINCIPAIS, "69.00",
                "Massa seca de trigo", "Camarão", "Lula", "Mexilhão", "Tomate", "Alho", "Azeite");
        prato(ingredientes, "Bowl de quinoa e grão-de-bico", "Quinoa, grão-de-bico, abobrinha, cenoura, pepino e limão.", Categorias.PRATOS_PRINCIPAIS, "45.00",
                "Quinoa", "Grão-de-bico", "Abobrinha", "Cenoura", "Pepino", "Azeite", "Limão siciliano");
        prato(ingredientes, "Berinjela assada ao pomodoro", "Berinjela assada com tomate, alho, manjericão e azeite.", Categorias.PRATOS_PRINCIPAIS, "41.00",
                "Berinjela", "Tomate", "Alho", "Manjericão", "Azeite");
        prato(ingredientes, "Tofu salteado ao shoyu", "Tofu com brócolis e cenoura salteados, servido com arroz.", Categorias.PRATOS_PRINCIPAIS, "47.00",
                "Tofu", "Shoyu tradicional", "Brócolis", "Cenoura", "Arroz", "Azeite");
        prato(ingredientes, "Bife grelhado com batata rústica", "Bife grelhado acompanhado de batatas ao alecrim.", Categorias.PRATOS_PRINCIPAIS, "68.00",
                "Carne bovina", "Batata", "Alecrim", "Azeite", "Sal");
        prato(ingredientes, "Lasanha de berinjela", "Berinjela em camadas com molho de tomate e queijos vegetarianos.", Categorias.PRATOS_PRINCIPAIS, "53.00",
                "Berinjela", "Tomate", "Queijo muçarela vegetariano", "Queijo parmesão vegetariano", "Manjericão");
        prato(ingredientes, "Polenta cremosa com ragu", "Polenta cremosa servida com ragu de carne cozido lentamente.", Categorias.PRATOS_PRINCIPAIS, "51.00",
                "Fubá de milho", "Ragu de carne", "Creme de leite", "Sal");
        prato(ingredientes, "Risoto de limão siciliano", "Arroz arbóreo com limão siciliano, azeite, salsinha e parmesão vegetariano.", Categorias.PRATOS_PRINCIPAIS, "48.00",
                "Arroz arbóreo", "Limão siciliano", "Azeite", "Salsinha", "Queijo parmesão vegetariano");
        prato(ingredientes, "Frango ao limone", "Peito de frango grelhado com molho de limão siciliano e arroz.", Categorias.PRATOS_PRINCIPAIS, "55.00",
                "Frango", "Limão siciliano", "Alho", "Azeite", "Arroz", "Sal");

        // Sobremesas
        prato(ingredientes, "Sorbet de manga", "Sorbet gelado de manga e limão, sem leite ou derivados na receita.", Categorias.SOBREMESAS, "19.00",
                "Manga", "Limão siciliano", "Água");
        prato(ingredientes, "Brownie de chocolate", "Brownie de cacau com farinha de trigo, ovo e manteiga.", Categorias.SOBREMESAS, "22.00",
                "Farinha de trigo", "Ovo", "Manteiga", "Cacau");
        prato(ingredientes, "Cheesecake de frutas vermelhas", "Cheesecake de cream cheese com cobertura de frutas vermelhas.", Categorias.SOBREMESAS, "25.00",
                "Cream cheese", "Ovo", "Biscoito de trigo", "Frutas vermelhas");
        prato(ingredientes, "Mousse de chocolate", "Mousse de cacau com creme de leite e ovos.", Categorias.SOBREMESAS, "21.00",
                "Chocolate amargo", "Creme de leite", "Ovo", "Cacau");
        prato(ingredientes, "Salada de frutas frescas", "Manga, laranja, maçã e frutas vermelhas da estação.", Categorias.SOBREMESAS, "18.00",
                "Manga", "Laranja", "Maçã", "Frutas vermelhas");
        prato(ingredientes, "Torta de limão", "Massa amanteigada com creme de limão e leite condensado.", Categorias.SOBREMESAS, "23.00",
                "Farinha de trigo", "Ovo", "Leite condensado", "Limão siciliano", "Manteiga");

        // Bebidas
        prato(ingredientes, "Espresso", "Café espresso curto, preparado na hora.", Categorias.BEBIDAS, "8.00",
                "Café", "Água");
        prato(ingredientes, "Suco natural de laranja", "Suco de laranja preparado na hora, 300 ml.", Categorias.BEBIDAS, "13.00",
                "Laranja", "Água");
        prato(ingredientes, "Chá gelado de hibisco", "Infusão de hibisco com limão, servida gelada.", Categorias.BEBIDAS, "12.00",
                "Hibisco", "Água", "Limão siciliano");
        prato(ingredientes, "Suco verde", "Suco de couve, maçã e limão, 300 ml.", Categorias.BEBIDAS, "14.00",
                "Couve", "Maçã", "Limão siciliano", "Água");
        prato(ingredientes, "Cappuccino italiano", "Café espresso com leite vaporizado e cacau.", Categorias.BEBIDAS, "15.00",
                "Café", "Leite", "Cacau");

        jdbcTemplate.update("INSERT INTO ohmelete_schema_migration(version) VALUES (?)", VERSAO);
    }

    private Map<String, Spec> especificacoes() {
        Map<String, Spec> s = new LinkedHashMap<>();

        // Ingredientes já existentes: preencher apenas valores nulos da migração anterior.
        s.put("Spaghetti", new Spec(null, null, true, null, null, null, null, null, null, null, null, null));
        s.put("Fettuccine", new Spec(null, null, true, null, null, null, null, null, null, null, null, null));
        s.put("Massa de lasanha", new Spec(null, null, true, null, null, null, null, null, null, null, null, null));
        s.put("Molho branco", new Spec(false, true, null, true, true, null, null, null, null, null, null, null));
        s.put("Ragù de carne", new Spec(false, false, null, null, null, null, null, null, null, null, null, null));
        s.put("Guanciale", meat());
        s.put("Ovo", egg());
        s.put("Parmesão", new Spec(false, null, false, null, true, false, false, false, false, false, false, false));
        s.put("Pecorino", new Spec(false, null, false, null, true, false, false, false, false, false, false, false));
        s.put("Muçarela", dairy());
        s.put("Ricota", dairyVegetarian());
        s.put("Burrata", new Spec(false, null, false, true, true, false, false, false, false, false, false, false));
        s.put("Manjericão", plant());
        s.put("Alho", plant());
        s.put("Azeite", plant());
        s.put("Tomate cereja", plant());
        s.put("Pão italiano", new Spec(null, null, true, null, null, null, null, null, null, null, null, null));
        s.put("Carne bovina", meat());
        s.put("Rúcula", plant());
        s.put("Mascarpone", dairyVegetarian());
        s.put("Café", plant());
        s.put("Cacau", plant());
        s.put("Creme de leite", dairyVegetarian());
        s.put("Frutas vermelhas", plant());
        s.put("Limão siciliano", plant());
        s.put("Açúcar", new Spec(null, true, false, false, false, false, false, false, false, false, false, false));
        s.put("Água", plant());

        // Ingredientes adicionais do catálogo de demonstração.
        s.put("Tomate", plant());
        s.put("Alface", plant());
        s.put("Pepino", plant());
        s.put("Fubá de milho", plant());
        s.put("Alecrim", plant());
        s.put("Cogumelos frescos", plant());
        s.put("Abóbora", plant());
        s.put("Salsinha", plant());
        s.put("Peixe branco", fish());
        s.put("Cebola", plant());
        s.put("Cebola roxa", plant());
        s.put("Coentro", plant());
        s.put("Pimenta dedo-de-moça", plant());
        s.put("Sal", plant());
        s.put("Arroz arbóreo", plant());
        s.put("Penne seco", wheatVegan());
        s.put("Nhoque de batata sem ovos", wheatVegan());
        s.put("Batata", plant());
        s.put("Farinha de trigo", wheatVegan());
        s.put("Frango", meat());
        s.put("Arroz", plant());
        s.put("Brócolis", plant());
        s.put("Salmão", fish());
        s.put("Abobrinha", plant());
        s.put("Cenoura", plant());
        s.put("Massa seca de trigo", wheatVegan());
        s.put("Camarão", crustacean());
        s.put("Lula", mollusc());
        s.put("Mexilhão", mollusc());
        s.put("Quinoa", plant());
        s.put("Grão-de-bico", plant());
        s.put("Berinjela", plant());
        s.put("Tofu", new Spec(true, true, false, false, false, false, true, false, false, false, false, false));
        s.put("Shoyu tradicional", new Spec(true, true, true, false, false, false, true, false, false, false, false, false));
        s.put("Queijo muçarela vegetariano", dairy());
        s.put("Queijo parmesão vegetariano", new Spec(false, true, false, null, true, false, false, false, false, false, false, false));
        s.put("Ragu de carne", new Spec(false, false, null, null, null, null, null, null, null, null, null, null));
        s.put("Manga", plant());
        s.put("Laranja", plant());
        s.put("Hibisco", plant());
        s.put("Couve", plant());
        s.put("Maçã", plant());
        s.put("Manteiga", dairyVegetarian());
        s.put("Cream cheese", dairyVegetarian());
        s.put("Biscoito de trigo", new Spec(null, true, true, null, null, null, null, false, false, false, false, false));
        s.put("Leite condensado", dairyVegetarian());
        s.put("Leite", dairyVegetarian());
        s.put("Chocolate amargo", new Spec(null, true, false, null, null, false, null, false, false, false, false, false));
        return s;
    }

    private void prato(Map<String, Ingrediente> ingredientes, String nome, String descricao,
                       String categoria, String preco, String... nomesIngredientes) {
        if (pratoRepository.existsByNomeIgnoreCase(nome)) return;
        Prato prato = new Prato();
        prato.setNome(nome);
        prato.setDescricao(descricao);
        prato.setCategoria(categoria);
        prato.setPreco(new BigDecimal(preco));
        prato.setDisponivel(true);
        // null é intencional: somente a cozinha pode confirmar ausência de contaminação cruzada.
        prato.setRiscoContaminacaoCruzada(null);
        for (String nomeIngrediente : nomesIngredientes) {
            Ingrediente ingrediente = ingredientes.get(nomeIngrediente);
            if (ingrediente == null) {
                throw new IllegalStateException("Ingrediente não cadastrado no catálogo: " + nomeIngrediente);
            }
            prato.getIngredientes().add(ingrediente);
        }
        pratoRepository.save(prato);
    }

    private void aplicarTudo(Ingrediente i, Spec s) {
        i.setVegano(s.vegano());
        i.setVegetariano(s.vegetariano());
        i.setContemGluten(s.gluten());
        i.setContemLactose(s.lactose());
        i.setContemLeite(s.leite());
        i.setContemOvos(s.ovos());
        i.setContemSoja(s.soja());
        i.setContemAmendoim(s.amendoim());
        i.setContemCastanhas(s.castanhas());
        i.setContemPeixes(s.peixes());
        i.setContemCrustaceos(s.crustaceos());
        i.setContemMoluscos(s.moluscos());
    }

    private void preencherDesconhecidos(Ingrediente i, Spec s) {
        if (i.getVegano() == null && s.vegano() != null) i.setVegano(s.vegano());
        if (i.getVegetariano() == null && s.vegetariano() != null) i.setVegetariano(s.vegetariano());
        if (i.getContemGluten() == null && s.gluten() != null) i.setContemGluten(s.gluten());
        if (i.getContemLactose() == null && s.lactose() != null) i.setContemLactose(s.lactose());
        if (i.getContemLeite() == null && s.leite() != null) i.setContemLeite(s.leite());
        if (i.getContemOvos() == null && s.ovos() != null) i.setContemOvos(s.ovos());
        if (i.getContemSoja() == null && s.soja() != null) i.setContemSoja(s.soja());
        if (i.getContemAmendoim() == null && s.amendoim() != null) i.setContemAmendoim(s.amendoim());
        if (i.getContemCastanhas() == null && s.castanhas() != null) i.setContemCastanhas(s.castanhas());
        if (i.getContemPeixes() == null && s.peixes() != null) i.setContemPeixes(s.peixes());
        if (i.getContemCrustaceos() == null && s.crustaceos() != null) i.setContemCrustaceos(s.crustaceos());
        if (i.getContemMoluscos() == null && s.moluscos() != null) i.setContemMoluscos(s.moluscos());
    }

    private static Spec plant() {
        return new Spec(true, true, false, false, false, false, false, false, false, false, false, false);
    }

    private static Spec wheatVegan() {
        return new Spec(true, true, true, false, false, false, false, false, false, false, false, false);
    }

    private static Spec meat() {
        return new Spec(false, false, false, false, false, false, false, false, false, false, false, false);
    }

    private static Spec egg() {
        return new Spec(false, true, false, false, false, true, false, false, false, false, false, false);
    }

    private static Spec dairy() {
        return new Spec(false, true, false, true, true, false, false, false, false, false, false, false);
    }

    private static Spec dairyVegetarian() {
        return dairy();
    }

    private static Spec fish() {
        return new Spec(false, false, false, false, false, false, false, false, false, true, false, false);
    }

    private static Spec crustacean() {
        return new Spec(false, false, false, false, false, false, false, false, false, false, true, false);
    }

    private static Spec mollusc() {
        return new Spec(false, false, false, false, false, false, false, false, false, false, false, true);
    }

    private record Spec(Boolean vegano, Boolean vegetariano, Boolean gluten, Boolean lactose, Boolean leite,
                        Boolean ovos, Boolean soja, Boolean amendoim, Boolean castanhas, Boolean peixes,
                        Boolean crustaceos, Boolean moluscos) {}
}
