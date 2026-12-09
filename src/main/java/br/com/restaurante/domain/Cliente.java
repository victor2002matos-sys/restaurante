package br.com.restaurante.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

/** Cliente do restaurante com suas preferências (RF002). */
@Entity
public class Cliente extends Pessoa {

    @Size(max = 255)
    private String preferencias;

    @Size(max = 255)
    private String alergias;

    @Column(name = "mesa_preferida")
    private Integer mesaPreferida;

    // Pode ficar nula no banco: clientes cadastrados por versões antigas não tinham senha.
    // A MigracaoClassificacaoAlergenos preenche essas senhas no primeiro start.
    private String senha;

    @ColumnDefault("false")
    @Column(name = "vegano", nullable = false)
    private boolean vegano = false;

    @ColumnDefault("false")
    @Column(name = "vegetariano", nullable = false)
    private boolean vegetariano = false;

    @ColumnDefault("false")
    @Column(name = "celiaco", nullable = false)
    private boolean celiaco = false;

    @ColumnDefault("false")
    @Column(name = "intolerante_lactose", nullable = false)
    private boolean intoleranteLactose = false;

    @Column(name = "aplicar_preferencias_automaticamente")
    private Boolean aplicarPreferenciasAutomaticamente = false;

    @Column(name = "outras_restricoes", length = 500)
    private String outrasRestricoes;

    public String getPreferencias() { return preferencias; }
    public void setPreferencias(String preferencias) { this.preferencias = preferencias; }
    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }
    public Integer getMesaPreferida() { return mesaPreferida; }
    public void setMesaPreferida(Integer mesaPreferida) { this.mesaPreferida = mesaPreferida; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public boolean isVegano() { return vegano; }
    public void setVegano(boolean vegano) { this.vegano = vegano; }
    public boolean isVegetariano() { return vegetariano; }
    public void setVegetariano(boolean vegetariano) { this.vegetariano = vegetariano; }
    public boolean isCeliaco() { return celiaco; }
    public void setCeliaco(boolean celiaco) { this.celiaco = celiaco; }
    public boolean isIntoleranteLactose() { return intoleranteLactose; }
    public void setIntoleranteLactose(boolean intoleranteLactose) { this.intoleranteLactose = intoleranteLactose; }
    public boolean isAplicarPreferenciasAutomaticamente() { return Boolean.TRUE.equals(aplicarPreferenciasAutomaticamente); }
    public void setAplicarPreferenciasAutomaticamente(Boolean aplicarPreferenciasAutomaticamente) { this.aplicarPreferenciasAutomaticamente = aplicarPreferenciasAutomaticamente; }
    public String getOutrasRestricoes() { return outrasRestricoes; }
    public void setOutrasRestricoes(String outrasRestricoes) { this.outrasRestricoes = outrasRestricoes; }
}
