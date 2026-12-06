package br.com.restaurante.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

/** Prato do cardápio (RF004, RF006). Preço pode ficar pendente apenas quando explicitamente marcado. */
@Entity
public class Prato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Size(max = 500)
    @Column(length = 500)
    private String descricao;

    @NotBlank(message = "Categoria é obrigatória")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String categoria;

    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @Column(nullable = true, precision = 10, scale = 2)
    private BigDecimal preco;

    /** Permite exibir um item ainda sem preço, sem torná-lo disponível para pedidos. */
    @Column(name = "preco_pendente")
    private Boolean precoPendente = false;

    /** Só permite filtros por composição quando a ficha da receita foi revisada como completa. */
    @Column(name = "composicao_completa")
    private Boolean composicaoCompleta = false;

    @Column(nullable = false)
    private boolean disponivel = true;

    /** Caminho local opcional, por exemplo /images/pratos/carbonara.jpg. */
    @Size(max = 300)
    @Column(name = "foto_url", length = 300)
    private String fotoUrl;

    /** null significa que a cozinha ainda não declarou o risco de contaminação cruzada. */
    @Column(name = "risco_contaminacao_cruzada")
    private Boolean riscoContaminacaoCruzada;

    @Size(max = 500)
    @Column(name = "observacao_alergenicos", length = 500)
    private String observacaoAlergenicos;

    @ManyToMany
    @JoinTable(name = "prato_ingrediente",
            joinColumns = @JoinColumn(name = "prato_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    @OrderBy("nome")
    private Set<Ingrediente> ingredientes = new LinkedHashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public boolean isPrecoPendente() { return Boolean.TRUE.equals(precoPendente); }
    public void setPrecoPendente(Boolean precoPendente) { this.precoPendente = precoPendente; }
    public boolean isComposicaoCompleta() { return Boolean.TRUE.equals(composicaoCompleta); }
    public void setComposicaoCompleta(Boolean composicaoCompleta) { this.composicaoCompleta = composicaoCompleta; }

    @AssertTrue(message = "Informe um preço válido ou marque o preço como pendente.")
    public boolean isPrecoConsistente() {
        return Boolean.TRUE.equals(precoPendente) ? preco == null : preco != null;
    }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    public Boolean getRiscoContaminacaoCruzada() { return riscoContaminacaoCruzada; }
    public void setRiscoContaminacaoCruzada(Boolean riscoContaminacaoCruzada) { this.riscoContaminacaoCruzada = riscoContaminacaoCruzada; }
    public boolean isPossuiRiscoContaminacaoCruzada() { return Boolean.TRUE.equals(riscoContaminacaoCruzada); }
    public String getObservacaoAlergenicos() { return observacaoAlergenicos; }
    public void setObservacaoAlergenicos(String observacaoAlergenicos) { this.observacaoAlergenicos = observacaoAlergenicos; }
    public Set<Ingrediente> getIngredientes() { return ingredientes; }
    public void setIngredientes(Set<Ingrediente> ingredientes) { this.ingredientes = ingredientes == null ? new LinkedHashSet<>() : ingredientes; }

    /** Um prato sem ingredientes ou com ingrediente desconhecido nunca recebe classificação positiva. */
    public boolean isVegano() {
        return !ingredientes.isEmpty() && ingredientes.stream().allMatch(i -> Boolean.TRUE.equals(i.getVegano()));
    }

    public boolean isVegetariano() {
        return !ingredientes.isEmpty() && ingredientes.stream().allMatch(i -> Boolean.TRUE.equals(i.getVegetariano()));
    }

    public boolean contemGluten() { return contem(Ingrediente::getContemGluten); }
    public boolean contemLactose() { return contem(Ingrediente::getContemLactose); }
    public boolean contemLeite() { return contem(Ingrediente::getContemLeite); }
    public boolean contemOvos() { return contem(Ingrediente::getContemOvos); }
    public boolean contemSoja() { return contem(Ingrediente::getContemSoja); }
    public boolean contemAmendoim() { return contem(Ingrediente::getContemAmendoim); }
    public boolean contemCastanhas() { return contem(Ingrediente::getContemCastanhas); }
    public boolean contemPeixes() { return contem(Ingrediente::getContemPeixes); }
    public boolean contemCrustaceos() { return contem(Ingrediente::getContemCrustaceos); }
    public boolean contemMoluscos() { return contem(Ingrediente::getContemMoluscos); }

    private boolean contem(Function<Ingrediente, Boolean> campo) {
        return ingredientes.stream().anyMatch(i -> Boolean.TRUE.equals(campo.apply(i)));
    }

    /**
     * Para declarar um prato seguro, todos os ingredientes precisam ter ausência confirmada
     * do alergênico e a cozinha precisa declarar ausência de risco de contaminação cruzada.
     */
    private boolean livreDeAlergeno(Function<Ingrediente, Boolean> campo) {
        return isComposicaoCompleta()
                && !ingredientes.isEmpty()
                && Boolean.FALSE.equals(riscoContaminacaoCruzada)
                && ingredientes.stream().allMatch(i -> Boolean.FALSE.equals(campo.apply(i)));
    }

    /** Filtra pela composição declarada, sem afirmar ausência de contaminação cruzada. */
    public boolean isReceitaSemGluten() { return receitaSem(Ingrediente::getContemGluten); }
    public boolean isReceitaSemLactose() { return receitaSem(Ingrediente::getContemLactose); }

    private boolean receitaSem(Function<Ingrediente, Boolean> campo) {
        return isComposicaoCompleta() && !ingredientes.isEmpty()
                && ingredientes.stream().allMatch(i -> Boolean.FALSE.equals(campo.apply(i)));
    }

    /** Selo estrito: composição completa, ausência confirmada e risco cruzado explicitamente negado. */
    public boolean isSemGluten() { return livreDeAlergeno(Ingrediente::getContemGluten); }
    public boolean isSemLactose() { return livreDeAlergeno(Ingrediente::getContemLactose); }
    public boolean isSemLeite() { return livreDeAlergeno(Ingrediente::getContemLeite); }
    public boolean isSemOvos() { return livreDeAlergeno(Ingrediente::getContemOvos); }
    public boolean isSemSoja() { return livreDeAlergeno(Ingrediente::getContemSoja); }
    public boolean isSemAmendoim() { return livreDeAlergeno(Ingrediente::getContemAmendoim); }
    public boolean isSemCastanhas() { return livreDeAlergeno(Ingrediente::getContemCastanhas); }
    public boolean isSemPeixes() { return livreDeAlergeno(Ingrediente::getContemPeixes); }
    public boolean isSemCrustaceos() { return livreDeAlergeno(Ingrediente::getContemCrustaceos); }
    public boolean isSemMoluscos() { return livreDeAlergeno(Ingrediente::getContemMoluscos); }

    /** Mantidos por compatibilidade com templates antigos; significam apenas a dieta indicada. */
    public boolean isSemVegano() { return isVegano(); }
    public boolean isSemVegetariano() { return isVegetariano(); }

    public boolean isLivreDeAlergene(String alergene) {
        if (alergene == null) return false;
        return switch (alergene.toLowerCase(Locale.ROOT)) {
            case "gluten" -> isSemGluten();
            case "lactose" -> isSemLactose();
            case "leite" -> isSemLeite();
            case "ovos" -> isSemOvos();
            case "soja" -> isSemSoja();
            case "amendoim" -> isSemAmendoim();
            case "castanhas" -> isSemCastanhas();
            case "peixes" -> isSemPeixes();
            case "crustaceos" -> isSemCrustaceos();
            case "moluscos" -> isSemMoluscos();
            default -> false;
        };
    }

    public boolean isLivreDeAlergene(List<String> alergentes) {
        return alergentes != null && !alergentes.isEmpty() && alergentes.stream().allMatch(this::isLivreDeAlergene);
    }

    /** Indica ao cliente quando faltam dados para avaliar a segurança alimentar do prato. */
    public boolean isClassificacaoAlergenicaDesconhecida() {
        if (!isComposicaoCompleta() || ingredientes.isEmpty() || riscoContaminacaoCruzada == null) return true;
        return ingredientes.stream().anyMatch(i ->
                i.getContemGluten() == null || i.getContemLactose() == null || i.getContemLeite() == null
                || i.getContemOvos() == null || i.getContemSoja() == null || i.getContemAmendoim() == null
                || i.getContemCastanhas() == null || i.getContemPeixes() == null
                || i.getContemCrustaceos() == null || i.getContemMoluscos() == null);
    }
}
