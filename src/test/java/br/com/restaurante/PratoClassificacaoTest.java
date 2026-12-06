package br.com.restaurante;

import br.com.restaurante.domain.Ingrediente;
import br.com.restaurante.domain.Prato;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PratoClassificacaoTest {

    private Ingrediente ingrediente(String nome, Boolean vegano, Boolean vegetariano,
                                    Boolean gluten, Boolean lactose, Boolean leite) {
        Ingrediente ingrediente = new Ingrediente(nome);
        ingrediente.setVegano(vegano);
        ingrediente.setVegetariano(vegetariano);
        ingrediente.setContemGluten(gluten);
        ingrediente.setContemLactose(lactose);
        ingrediente.setContemLeite(leite);
        ingrediente.setContemOvos(false);
        ingrediente.setContemSoja(false);
        ingrediente.setContemAmendoim(false);
        ingrediente.setContemCastanhas(false);
        ingrediente.setContemPeixes(false);
        ingrediente.setContemCrustaceos(false);
        ingrediente.setContemMoluscos(false);
        return ingrediente;
    }

    @Test
    void pratoVeganoExigeTodosOsIngredientesConfirmadosComoVeganos() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Tomate", true, true, false, false, false));
        prato.getIngredientes().add(ingrediente("Azeite", true, true, false, false, false));

        assertThat(prato.isVegano()).isTrue();
        assertThat(prato.isVegetariano()).isTrue();
    }

    @Test
    void ingredienteDesconhecidoNaoGeraClassificacaoVeganaOuVegetariana() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Molho sem ficha", null, null, null, null, null));

        assertThat(prato.isVegano()).isFalse();
        assertThat(prato.isVegetariano()).isFalse();
    }

    @Test
    void pratoSemIngredientesNaoRecebeClassificacaoPositiva() {
        Prato prato = new Prato();

        assertThat(prato.isVegano()).isFalse();
        assertThat(prato.isVegetariano()).isFalse();
        assertThat(prato.isSemGluten()).isFalse();
    }

    @Test
    void alergenoSoEhConsideradoAusenteComTodosOsIngredientesEPreparoConfirmados() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Arroz", true, true, false, false, false));
        prato.setComposicaoCompleta(true);
        prato.setRiscoContaminacaoCruzada(false);

        assertThat(prato.isReceitaSemGluten()).isTrue();
        assertThat(prato.isSemGluten()).isTrue();
    }

    @Test
    void riscoDeContaminacaoCruzadaDesconhecidoBloqueiaSeloLivreDeAlergeno() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Arroz", true, true, false, false, false));
        prato.setComposicaoCompleta(true);
        prato.setRiscoContaminacaoCruzada(null);

        assertThat(prato.isReceitaSemGluten()).isTrue();
        assertThat(prato.isSemGluten()).isFalse();
        assertThat(prato.isClassificacaoAlergenicaDesconhecida()).isTrue();
    }

    @Test
    void lactoseELeiteSaoClassificacoesDiferentes() {
        Prato prato = new Prato();
        Ingrediente produtoSemLactoseComLeite = ingrediente("Produto lácteo sem lactose", false, true,
                false, false, true);
        prato.getIngredientes().add(produtoSemLactoseComLeite);
        prato.setComposicaoCompleta(true);
        prato.setRiscoContaminacaoCruzada(false);

        assertThat(prato.isReceitaSemLactose()).isTrue();
        assertThat(prato.isSemLactose()).isTrue();
        assertThat(prato.isSemLeite()).isFalse();
    }


    @Test
    void fichaIncompletaNaoEntraNoFiltroDeReceitaSemGluten() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Arroz", true, true, false, false, false));
        prato.setComposicaoCompleta(false);
        prato.setRiscoContaminacaoCruzada(null);

        assertThat(prato.isReceitaSemGluten()).isFalse();
        assertThat(prato.isSemGluten()).isFalse();
    }

    @Test
    void ingredienteComGlutenDesconhecidoNaoEntraNoFiltroDeReceitaSemGluten() {
        Prato prato = new Prato();
        prato.getIngredientes().add(ingrediente("Arroz", true, true, false, false, false));
        prato.getIngredientes().add(ingrediente("Molho sem ficha", null, null, null, false, false));
        prato.setComposicaoCompleta(true);

        assertThat(prato.isReceitaSemGluten()).isFalse();
    }

    @Test
    void precoPendentePrecisaSerExplicitamenteMarcado() {
        Prato prato = new Prato();
        prato.setPreco(null);
        prato.setPrecoPendente(false);
        assertThat(prato.isPrecoConsistente()).isFalse();

        prato.setPrecoPendente(true);
        assertThat(prato.isPrecoConsistente()).isTrue();
    }

}
