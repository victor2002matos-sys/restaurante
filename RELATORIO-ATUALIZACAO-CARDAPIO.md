# Relatório técnico — atualização do cardápio OHMELETE

## Diagnóstico dos filtros

O filtro antigo de glúten/lactose chamava `Prato.isSemGluten()` e `Prato.isSemLactose()`. Esses métodos não verificam apenas a composição dos ingredientes: exigem também que a ficha esteja completa e que a cozinha tenha marcado explicitamente `risco_contaminacao_cruzada = false`. A carga dos 45 pratos deixa esse risco como `NULL` (desconhecido), então o filtro estrito devolvia zero mesmo quando a receita cadastrada não listava glúten ou lactose.

A correção separa duas coisas que não devem ser confundidas:

- **Filtro manual por composição:** verifica se todos os ingredientes cadastrados estão explicitamente classificados como não contendo glúten/lactose e se a ficha foi marcada como completa. O cardápio exibe aviso quando o risco cruzado ainda é desconhecido.
- **Preferência automática de cliente celíaco/intolerante:** continua usando o critério estrito, que também exige confirmação da cozinha de que não há contaminação cruzada.

Nenhum `NULL` é convertido em `false`. A tela administrativa ganhou um campo para indicar que a ficha de ingredientes foi revisada como completa. O campo de risco cruzado continua separado e precisa ser confirmado pela cozinha.

## Contagem estimada a partir das receitas do código-fonte

Com a carga atual de 45 pratos, correção dos componentes descritos mas ausentes na relação (pimenta-do-reino da carbonara, manteiga do Alfredo, biscoito do tiramisù e massa do cannoli) e as fichas revisadas:

- **29 receitas** ficam sem glúten segundo os ingredientes explicitamente cadastrados: Burrata, Carpaccio, Panna cotta, Limonada siciliana, Água mineral, Salada caprese, Salada verde da casa, Polenta crocante com alecrim, Cogumelos salteados no alho, Ceviche de peixe branco, Homus de grão-de-bico, Creme de abóbora assada, Risoto vegano de cogumelos, Frango grelhado com arroz e brócolis, Salmão grelhado com legumes, Bowl de quinoa e grão-de-bico, Berinjela assada ao pomodoro, Bife grelhado com batata rústica, Lasanha de berinjela, Risoto de limão siciliano, Frango ao limone, Sorbet de manga, Mousse de chocolate, Salada de frutas frescas, Espresso, Suco natural de laranja, Chá gelado de hibisco, Suco verde e Cappuccino italiano.
- **25 receitas** ficam sem lactose segundo os ingredientes explicitamente cadastrados: Limonada siciliana, Água mineral, Salada verde da casa, Polenta crocante com alecrim, Cogumelos salteados no alho, Ceviche de peixe branco, Homus de grão-de-bico, Creme de abóbora assada, Risoto vegano de cogumelos, Penne all'arrabbiata, Nhoque de batata ao sugo, Frango grelhado com arroz e brócolis, Salmão grelhado com legumes, Linguine ai frutti di mare, Bowl de quinoa e grão-de-bico, Berinjela assada ao pomodoro, Tofu salteado ao shoyu, Bife grelhado com batata rústica, Frango ao limone, Sorbet de manga, Salada de frutas frescas, Espresso, Suco natural de laranja, Chá gelado de hibisco e Suco verde.
- **0 pratos** podem receber selo estrito de segurança sem glúten/sem lactose enquanto o risco de contaminação cruzada permanecer desconhecido.

Esses números são uma leitura da carga inicial do projeto, não uma consulta à instância PostgreSQL do computador do usuário. O arquivo `banco/auditoria-filtros.sql` permite confirmar os totais reais no banco local após a atualização. Se alguém já alterou fichas no painel, os números podem ser diferentes.

## Bebidas

- **Caipirinha da Loira:** categoria Bebidas; receita proposta com cachaça prata, limão-taiti, xarope artesanal de capim-limão e gengibre, maracujá e hortelã. Preço definido em R$ 18,00. Aparece no cardápio com preço e pode ser incluída em pedidos e promoções.
- **Copão da Morena:** categoria Bebidas; gin tropical com energético tropical e gelo de coco; R$ 10,00.

O cadastro usa busca por nome sem diferenciar maiúsculas/minúsculas e uma versão de migração, evitando duplicatas nas próximas inicializações.

## Fotografias

Foram preparadas 24 associações de fotografias reais do Unsplash, com página e fotógrafo registrados em `CATALOGO-IMAGENS.md`. O runner as grava apenas quando encontra o prato e o campo de imagem está vazio. As páginas foram verificadas como gratuitas sob a Unsplash License; não foram geradas imagens por IA. Outros 23 itens permanecem pendentes por não haver correspondência suficientemente específica/segura; a lista está no catálogo de imagens.

As fotos serão carregadas por URLs estáveis do CDN Unsplash, não armazenadas localmente. Elas não são URLs temporárias de busca, mas dependem de conexão externa no navegador. A associação no banco ainda depende da aplicação do patch e da execução da migração na instância local.

## Preservação e limitações

- Nenhum dos 45 pratos originais é apagado ou recriado.
- As relações de ingredientes existentes são preservadas; apenas componentes explicitamente descritos e ausentes foram adicionados aos quatro pratos citados.
- Fotografias existentes não são sobrescritas.
- Itens que ainda estiverem com preço pendente ficam fora do fluxo de pedidos e promoções. A Caipirinha da Loira já possui preço definido de R$ 18,00.
- A aplicação não foi conectada ao PostgreSQL real do computador do usuário nesta execução. Portanto, o número exato de registros, eventuais alterações manuais e os testes integrados de navegação precisam ser confirmados no ambiente local com o SQL de auditoria e o roteiro de validação.

## Testes executados nesta preparação

- Verificação estática: 44 fichas de receitas programadas para revisão; 24 associações de fotografias; chaves de tradução sem duplicidade; templates alterados analisados como HTML; equilíbrio de chaves de bloco nos arquivos Java alterados.
- Simulação da classificação a partir das especificações dos ingredientes do catálogo: 29 candidatos por composição sem glúten e 25 por composição sem lactose.
- **Testes Maven/JUnit não puderam ser executados:** o Maven Wrapper tentou baixar Maven 3.10.0 do Maven Central e a transferência falhou por indisponibilidade de rede no ambiente desta preparação.
- **Teste integrado com o PostgreSQL local e teste visual no navegador não foram executados:** esta preparação não tem conexão com o Docker/banco do computador do usuário. O SQL de auditoria e a lista de validação manual foram incluídos no pacote.
