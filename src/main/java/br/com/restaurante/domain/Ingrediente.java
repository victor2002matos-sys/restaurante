package br.com.restaurante.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Ingrediente com classificação alimentar em três estados.
 * true = contém/é; false = ausência/não contém confirmada; null = desconhecido.
 * Nunca interprete null como ausência de alergênico.
 */
@Entity
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(name = "vegano")
    private Boolean vegano;

    @Column(name = "vegetariano")
    private Boolean vegetariano;

    @Column(name = "contem_gluten")
    private Boolean contemGluten;

    @Column(name = "contem_lactose")
    private Boolean contemLactose;

    @Column(name = "contem_leite")
    private Boolean contemLeite;

    @Column(name = "contem_ovos")
    private Boolean contemOvos;

    @Column(name = "contem_soja")
    private Boolean contemSoja;

    @Column(name = "contem_amendoim")
    private Boolean contemAmendoim;

    @Column(name = "contem_castanhas")
    private Boolean contemCastanhas;

    @Column(name = "contem_peixes")
    private Boolean contemPeixes;

    @Column(name = "contem_crustaceos")
    private Boolean contemCrustaceos;

    @Column(name = "contem_moluscos")
    private Boolean contemMoluscos;

    public Ingrediente() {}

    /** Ingredientes novos começam sem classificação, nunca como "livres". */
    public Ingrediente(String nome) { this.nome = nome; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Boolean getVegano() { return vegano; }
    public void setVegano(Boolean vegano) { this.vegano = vegano; }
    public Boolean getVegetariano() { return vegetariano; }
    public void setVegetariano(Boolean vegetariano) { this.vegetariano = vegetariano; }
    public Boolean getContemGluten() { return contemGluten; }
    public void setContemGluten(Boolean contemGluten) { this.contemGluten = contemGluten; }
    public Boolean getContemLactose() { return contemLactose; }
    public void setContemLactose(Boolean contemLactose) { this.contemLactose = contemLactose; }
    public Boolean getContemLeite() { return contemLeite; }
    public void setContemLeite(Boolean contemLeite) { this.contemLeite = contemLeite; }
    public Boolean getContemOvos() { return contemOvos; }
    public void setContemOvos(Boolean contemOvos) { this.contemOvos = contemOvos; }
    public Boolean getContemSoja() { return contemSoja; }
    public void setContemSoja(Boolean contemSoja) { this.contemSoja = contemSoja; }
    public Boolean getContemAmendoim() { return contemAmendoim; }
    public void setContemAmendoim(Boolean contemAmendoim) { this.contemAmendoim = contemAmendoim; }
    public Boolean getContemCastanhas() { return contemCastanhas; }
    public void setContemCastanhas(Boolean contemCastanhas) { this.contemCastanhas = contemCastanhas; }
    public Boolean getContemPeixes() { return contemPeixes; }
    public void setContemPeixes(Boolean contemPeixes) { this.contemPeixes = contemPeixes; }
    public Boolean getContemCrustaceos() { return contemCrustaceos; }
    public void setContemCrustaceos(Boolean contemCrustaceos) { this.contemCrustaceos = contemCrustaceos; }
    public Boolean getContemMoluscos() { return contemMoluscos; }
    public void setContemMoluscos(Boolean contemMoluscos) { this.contemMoluscos = contemMoluscos; }
}
