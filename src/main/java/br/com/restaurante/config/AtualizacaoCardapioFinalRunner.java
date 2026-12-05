package br.com.restaurante.config;

import br.com.restaurante.domain.Categorias;
import br.com.restaurante.domain.Ingrediente;
import br.com.restaurante.domain.Prato;
import br.com.restaurante.repository.IngredienteRepository;
import br.com.restaurante.repository.PratoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Atualização aditiva e idempotente do catálogo: completa fichas conhecidas, registra bebidas
 * sem duplicar nomes e associa fotografias reais do Unsplash sem sobrescrever imagens existentes.
 */
@Component
@Order(3)
public class AtualizacaoCardapioFinalRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AtualizacaoCardapioFinalRunner.class);
    private static final String VERSAO = "2026-12-03-cardapio-ajustes-filtros-imagens-v3";

    private final IngredienteRepository ingredienteRepository;
    private final PratoRepository pratoRepository;
    private final JdbcTemplate jdbcTemplate;

    public AtualizacaoCardapioFinalRunner(IngredienteRepository ingredienteRepository,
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
        if (aplicada != null && aplicada > 0L) return;

        // O preço da Caipirinha da Loira foi definido em R$ 18,00; pedidos e promoções podem utilizá-la.
        jdbcTemplate.execute("ALTER TABLE prato ALTER COLUMN preco DROP NOT NULL");
        jdbcTemplate.update("UPDATE prato SET preco_pendente = FALSE WHERE preco_pendente IS NULL AND preco IS NOT NULL");

        completarIngredientesConhecidos();
        completarFichasDasReceitas();
        cadastrarBebidas();
        associarFotografiasReais();

        jdbcTemplate.update("INSERT INTO ohmelete_schema_migration(version) VALUES (?)", VERSAO);
        log.info("Atualização final do cardápio aplicada: bebidas idempotentes, fichas revisadas e fotografias associadas.");
    }

    private void completarIngredientesConhecidos() {
        Ingrediente pimenta = obterOuCriar("Pimenta-do-reino");
        if (pimenta.getVegano() == null) pimenta.setVegano(true);
        if (pimenta.getVegetariano() == null) pimenta.setVegetariano(true);
        if (pimenta.getContemGluten() == null) pimenta.setContemGluten(false);
        if (pimenta.getContemLactose() == null) pimenta.setContemLactose(false);
        if (pimenta.getContemLeite() == null) pimenta.setContemLeite(false);
        if (pimenta.getContemOvos() == null) pimenta.setContemOvos(false);
        if (pimenta.getContemSoja() == null) pimenta.setContemSoja(false);
        if (pimenta.getContemAmendoim() == null) pimenta.setContemAmendoim(false);
        if (pimenta.getContemCastanhas() == null) pimenta.setContemCastanhas(false);
        if (pimenta.getContemPeixes() == null) pimenta.setContemPeixes(false);
        if (pimenta.getContemCrustaceos() == null) pimenta.setContemCrustaceos(false);
        if (pimenta.getContemMoluscos() == null) pimenta.setContemMoluscos(false);
        ingredienteRepository.save(pimenta);

        // A massa tradicional de cannoli contém farinha de trigo; os demais alergênicos permanecem desconhecidos.
        Ingrediente massaCannoli = obterOuCriar("Massa de cannoli");
        if (massaCannoli.getContemGluten() == null) massaCannoli.setContemGluten(true);
        ingredienteRepository.save(massaCannoli);

        // Biscoito de trigo já é cadastrado pelo catálogo complementar; se faltar, não presumimos ausência de glúten.
        Ingrediente biscoito = obterOuCriar("Biscoito de trigo");
        if (biscoito.getContemGluten() == null) biscoito.setContemGluten(true);
        ingredienteRepository.save(biscoito);

        // Manteiga é explicitada na descrição original do Fettuccine Alfredo.
        Ingrediente manteiga = obterOuCriar("Manteiga");
        if (manteiga.getVegano() == null) manteiga.setVegano(false);
        if (manteiga.getVegetariano() == null) manteiga.setVegetariano(true);
        if (manteiga.getContemGluten() == null) manteiga.setContemGluten(false);
        if (manteiga.getContemLactose() == null) manteiga.setContemLactose(true);
        if (manteiga.getContemLeite() == null) manteiga.setContemLeite(true);
        ingredienteRepository.save(manteiga);

        incluirIngrediente("Spaghetti alla carbonara", pimenta);
        incluirIngrediente("Fettuccine Alfredo", manteiga);
        incluirIngrediente("Tiramisù", biscoito);
        incluirIngrediente("Cannoli siciliano", massaCannoli);
    }

    private void completarFichasDasReceitas() {
        // Estes nomes correspondem às 11 receitas originais com ficha de ingredientes disponível
        // e às 33 receitas do catálogo complementar. O vinho em taça permanece sem composição cadastrada.
        List<String> fichasRevisadas = List.of(
                "Bruschetta al pomodoro", "Burrata", "Carpaccio", "Spaghetti alla carbonara",
                "Fettuccine Alfredo", "Lasanha à bolonhesa", "Tiramisù", "Panna cotta",
                "Cannoli siciliano", "Limonada siciliana", "Água mineral",
                "Salada caprese", "Salada verde da casa", "Polenta crocante com alecrim",
                "Cogumelos salteados no alho", "Ceviche de peixe branco", "Homus de grão-de-bico",
                "Creme de abóbora assada", "Crostini de tomate e manjericão", "Risoto vegano de cogumelos",
                "Penne all'arrabbiata", "Nhoque de batata ao sugo", "Frango grelhado com arroz e brócolis",
                "Salmão grelhado com legumes", "Linguine ai frutti di mare", "Bowl de quinoa e grão-de-bico",
                "Berinjela assada ao pomodoro", "Tofu salteado ao shoyu", "Bife grelhado com batata rústica",
                "Lasanha de berinjela", "Polenta cremosa com ragu", "Risoto de limão siciliano",
                "Frango ao limone", "Sorbet de manga", "Brownie de chocolate",
                "Cheesecake de frutas vermelhas", "Mousse de chocolate", "Salada de frutas frescas",
                "Torta de limão", "Espresso", "Suco natural de laranja", "Chá gelado de hibisco",
                "Suco verde", "Cappuccino italiano"
        );
        for (String nome : fichasRevisadas) {
            pratoRepository.findByNomeIgnoreCase(nome).ifPresent(prato -> {
                if (!prato.getIngredientes().isEmpty()) {
                    prato.setComposicaoCompleta(true);
                    pratoRepository.save(prato);
                }
            });
        }
    }

    private void cadastrarBebidas() {
        Ingrediente cachaca = obterOuCriar("Cachaça prata");
        Ingrediente limao = ingredienteVegetal("Limão tahiti");
        Ingrediente acucar = obterOuCriar("Açúcar");
        Ingrediente capimLimao = ingredienteVegetal("Capim-limão");
        Ingrediente gengibre = ingredienteVegetal("Gengibre");
        Ingrediente maracuja = ingredienteVegetal("Maracujá");
        Ingrediente hortela = ingredienteVegetal("Hortelã");
        Ingrediente gelo = ingredienteVegetal("Gelo");
        ingredienteRepository.saveAll(List.of(cachaca, limao, acucar, capimLimao, gengibre, maracuja, hortela, gelo));

        Prato caipirinha = pratoRepository.findByNomeIgnoreCase("Caipirinha da Loira").orElseGet(Prato::new);
        boolean novaCaipirinha = caipirinha.getId() == null;
        caipirinha.setNome("Caipirinha da Loira");
        caipirinha.setCategoria(Categorias.BEBIDAS);
        caipirinha.setDescricao("Cachaça prata com limão-taiti macerado, xarope artesanal de capim-limão e gengibre, toque de maracujá e hortelã, servida com gelo triturado.");
        caipirinha.setPreco(new BigDecimal("18.00"));
        caipirinha.setPrecoPendente(false);
        caipirinha.setDisponivel(true);
        caipirinha.setComposicaoCompleta(true);
        if (novaCaipirinha) caipirinha.setRiscoContaminacaoCruzada(null);
        caipirinha.getIngredientes().addAll(List.of(cachaca, limao, acucar, capimLimao, gengibre, maracuja, hortela, gelo));
        pratoRepository.save(caipirinha);

        Ingrediente gin = obterOuCriar("Gin");
        Ingrediente energetico = obterOuCriar("Energético tropical");
        Ingrediente geloCoco = obterOuCriar("Gelo de coco");
        ingredienteRepository.saveAll(List.of(gin, energetico, geloCoco));

        Prato copao = pratoRepository.findByNomeIgnoreCase("Copão da Morena").orElseGet(Prato::new);
        boolean novoCopao = copao.getId() == null;
        copao.setNome("Copão da Morena");
        copao.setCategoria(Categorias.BEBIDAS);
        copao.setDescricao("Gin tropical com energético tropical e um gelo de coco.");
        copao.setPreco(new BigDecimal("10.00"));
        copao.setPrecoPendente(false);
        copao.setDisponivel(true);
        copao.setComposicaoCompleta(true);
        if (novoCopao) copao.setRiscoContaminacaoCruzada(null);
        copao.getIngredientes().addAll(List.of(gin, energetico, geloCoco));
        pratoRepository.save(copao);
    }

    private void associarFotografiasReais() {
        Map<String, String> fotos = new LinkedHashMap<>();
        fotos.put("Bruschetta al pomodoro", foto("photo-1792736945306-ad15bd4cc438"));
        fotos.put("Burrata", foto("photo-1760023570385-ee484f7076b3"));
        fotos.put("Carpaccio", foto("photo-1769638913675-49d0fc2ca54c"));
        fotos.put("Spaghetti alla carbonara", foto("photo-1633337474564-1d9478ca4e2e"));
        fotos.put("Lasanha à bolonhesa", foto("photo-1767065584383-24ee9d407947"));
        fotos.put("Tiramisù", foto("photo-1768225385872-03945d45a0d3"));
        fotos.put("Panna cotta", foto("photo-1501199643997-e3ed9bfbd317"));
        fotos.put("Cannoli siciliano", foto("photo-1773113634788-9329d4db6141"));
        fotos.put("Nhoque de batata ao sugo", foto("photo-1778837224436-82a8f1fa8bb1"));
        fotos.put("Homus de grão-de-bico", foto("photo-1673960854897-749f9d9ebafc"));
        fotos.put("Cheesecake de frutas vermelhas", foto("photo-1763161693167-d5c117505cde"));
        fotos.put("Brownie de chocolate", foto("photo-1777647364657-2319b02095de"));
        fotos.put("Mousse de chocolate", foto("photo-1777897396228-8b1d68cc51a6"));
        fotos.put("Torta de limão", foto("photo-1774119729324-a43894d5649c"));
        fotos.put("Espresso", foto("photo-1753069490868-0b9d8b62b1b2"));
        fotos.put("Suco natural de laranja", foto("photo-1631791956405-4160558d0faf"));
        fotos.put("Cappuccino italiano", foto("photo-1700127272763-b775d79ecd8c"));
        fotos.put("Polenta crocante com alecrim", foto("photo-1643013909693-a557bf8ba4fd"));
        fotos.put("Salada verde da casa", foto("photo-1773902280003-a769eb447460"));
        fotos.put("Salmão grelhado com legumes", foto("photo-1747097950921-6e273f14b47f"));
        fotos.put("Bife grelhado com batata rústica", foto("photo-1678684279246-96e6afb970f2"));
        fotos.put("Lasanha de berinjela", foto("photo-1753775290758-bf6f5ab2cd43"));
        fotos.put("Salada de frutas frescas", foto("photo-1774041877283-a3aaad1f2ad2"));
        fotos.put("Caipirinha da Loira", foto("photo-1512144981474-0003a89c0165"));
        fotos.put("Fettuccine Alfredo", foto("photo-1748012199657-3f34292cdf70"));
        fotos.put("Limonada siciliana", foto("photo-1754317893261-9a0121d6954b"));
        fotos.put("Água mineral", foto("photo-1564919415179-752ca9dadcdf"));
        fotos.put("Vinho tinto (taça)", foto("photo-1586124288020-1d7436afd010"));
        fotos.put("Vinho tinto", foto("photo-1586124288020-1d7436afd010"));
        fotos.put("Salada caprese", foto("photo-1769458313937-b5ad8f84942e"));
        fotos.put("Cogumelos salteados no alho", foto("photo-1772198537624-5501e3667457"));
        fotos.put("Risoto vegano de cogumelos", foto("photo-1791409287840-f56f8611bc84"));
        fotos.put("Ceviche de peixe branco", foto("photo-1761314037195-1508e44c6bd2"));
        fotos.put("Creme de abóbora assada", foto("photo-1764015939108-7963106fa73b"));
        fotos.put("Crostini de tomate e manjericão", foto("photo-1792736945306-ad15bd4cc438"));
        fotos.put("Penne all'arrabbiata", foto("photo-1788599760197-81e54ec9c36a"));
        fotos.put("Frango grelhado com arroz e brócolis", foto("photo-1707576517956-3d2095617619"));
        fotos.put("Linguine ai frutti di mare", foto("photo-1655279561980-c72226ffe505"));
        fotos.put("Bowl de quinoa e grão-de-bico", foto("photo-1771074168450-11e3f8b7aa53"));
        fotos.put("Berinjela assada ao pomodoro", foto("photo-1792354109416-743ba51c2e56"));
        fotos.put("Tofu salteado ao shoyu", foto("photo-1788536441971-50e7c6a5aa96"));
        fotos.put("Polenta cremosa com ragu", foto("photo-1778851182989-ea3f9d2d280b"));
        fotos.put("Risoto de limão siciliano", foto("photo-1541014597398-cd43df0833c2"));
        fotos.put("Frango ao limone", foto("photo-1532550907401-a500c9a57435"));
        fotos.put("Sorbet de manga", foto("photo-1529790912688-db5fec227b5a"));
        fotos.put("Chá gelado de hibisco", foto("photo-1758705206938-a196ac3ae3bb"));
        fotos.put("Suco verde", foto("photo-1649361730070-ea225ddf8c41"));
        fotos.put("Copão da Morena", "/images/copao-da-morena.jpeg");

        fotos.forEach((nome, url) -> pratoRepository.findByNomeIgnoreCase(nome).ifPresent(prato -> {
            String fotoAtual = prato.getFotoUrl();
            boolean fotoAntigaDoCopao = "Copão da Morena".equals(nome)
                    && fotoAtual != null
                    && fotoAtual.contains("copao-da-morena.webp");
            if (fotoAtual == null || fotoAtual.isBlank() || fotoAntigaDoCopao) {
                prato.setFotoUrl(url);
                pratoRepository.save(prato);
            }
        }));
    }

    private void incluirIngrediente(String nomePrato, Ingrediente ingrediente) {
        pratoRepository.findByNomeIgnoreCase(nomePrato).ifPresent(prato -> {
            if (prato.getIngredientes().stream().noneMatch(i -> i.getId().equals(ingrediente.getId()))) {
                prato.getIngredientes().add(ingrediente);
                pratoRepository.save(prato);
            }
        });
    }

    private Ingrediente ingredienteVegetal(String nome) {
        Ingrediente ingrediente = obterOuCriar(nome);
        if (ingrediente.getVegano() == null) ingrediente.setVegano(true);
        if (ingrediente.getVegetariano() == null) ingrediente.setVegetariano(true);
        if (ingrediente.getContemGluten() == null) ingrediente.setContemGluten(false);
        if (ingrediente.getContemLactose() == null) ingrediente.setContemLactose(false);
        if (ingrediente.getContemLeite() == null) ingrediente.setContemLeite(false);
        if (ingrediente.getContemOvos() == null) ingrediente.setContemOvos(false);
        if (ingrediente.getContemSoja() == null) ingrediente.setContemSoja(false);
        if (ingrediente.getContemAmendoim() == null) ingrediente.setContemAmendoim(false);
        if (ingrediente.getContemCastanhas() == null) ingrediente.setContemCastanhas(false);
        if (ingrediente.getContemPeixes() == null) ingrediente.setContemPeixes(false);
        if (ingrediente.getContemCrustaceos() == null) ingrediente.setContemCrustaceos(false);
        if (ingrediente.getContemMoluscos() == null) ingrediente.setContemMoluscos(false);
        return ingrediente;
    }

    private Ingrediente obterOuCriar(String nome) {
        return ingredienteRepository.findByNomeIgnoreCase(nome).orElseGet(() -> new Ingrediente(nome));
    }

    private static String foto(String photoId) {
        return "https://images.unsplash.com/" + photoId + "?auto=format&fit=crop&w=1200&q=85";
    }
}
