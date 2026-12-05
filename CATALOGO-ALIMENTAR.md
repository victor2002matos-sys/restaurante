# OHMELETE — catálogo complementar e revisão alimentar

## O que a atualização acrescenta

A carga complementar acrescenta 33 pratos de demonstração ao catálogo original de 12 pratos, totalizando 45 quando o banco parte somente dos dados iniciais. Os itens são divididos em entradas, pratos principais, sobremesas e bebidas.

A carga é executada uma única vez, identificada pela versão `2026-12-02-catalogo-complementar-v1` na tabela `ohmelete_schema_migration`. Ela não apaga pratos, pedidos ou ingredientes existentes e não recria dados que o gerente remover depois da carga.

## Classificações

Os campos alimentares usam três estados:

- `true`: contém o alergênico / pertence à dieta indicada;
- `false`: ausência ou classificação negativa confirmada;
- `NULL`: desconhecido, sem ficha técnica suficiente.

A atualização preenche apenas campos `NULL` de ingredientes de demonstração cuja composição simples é conhecida. Campos já preenchidos são preservados. Ingredientes compostos ou de composição variável permanecem desconhecidos quando a receita ou a ficha técnica não permite concluir.

## Por que alguns filtros ainda podem retornar poucos pratos

Os filtros de alergênicos são deliberadamente conservadores. Um prato só aparece como livre de um alergênico quando:

1. todos os ingredientes têm `false` confirmado para aquele alergênico;
2. o risco de contaminação cruzada do prato foi explicitamente marcado como `Não há risco (confirmado pela cozinha)`.

O campo de risco de contaminação cruzada permanece `NULL` nos pratos novos. O software não conhece o processo real da cozinha e não pode presumir segregação de utensílios, superfícies, óleo, equipamentos ou armazenamento.

## Como liberar os filtros após revisão

1. Entre com perfil Gerente.
2. Abra **Administração → Ingredientes**.
3. Edite cada ingrediente pendente com base na ficha técnica e nas informações do fornecedor. Use `Desconhecido` quando não houver confirmação.
4. Abra **Administração → Pratos**.
5. Edite cada prato e informe se há risco de contaminação cruzada, com confirmação da equipe responsável pela preparação.
6. A listagem administrativa sinaliza `Revisão pendente`, `Risco informado` ou `Dados confirmados`.

## Importante

Os pratos e preços adicionados são dados de demonstração, não uma carta comercial validada. O restaurante deve revisar nomes, receitas, preços, fornecedores, porções e processos antes de apresentar o cardápio ao público. As classificações não substituem avaliação técnica nem garantem segurança clínica para pessoas com alergias ou doença celíaca.
