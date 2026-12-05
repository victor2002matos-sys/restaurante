-- Execute no banco restaurante (PostgreSQL) depois de iniciar a versão atualizada.
-- Os filtros manuais mostram compatibilidade da composição cadastrada.
-- A confirmação de segurança exige também risco_contaminacao_cruzada = FALSE.

SELECT
    COUNT(*) AS pratos_disponiveis,
    COUNT(*) FILTER (WHERE lower(p.nome) NOT IN (lower('Caipirinha da Loira'), lower('Copão da Morena'))) AS pratos_anteriores_as_duas_bebidas,
    COUNT(*) FILTER (WHERE lower(p.nome) IN (lower('Caipirinha da Loira'), lower('Copão da Morena'))) AS bebidas_solicitadas,
    COUNT(*) FILTER (WHERE p.preco_pendente IS TRUE) AS itens_com_preco_pendente,
    COUNT(*) FILTER (WHERE p.composicao_completa IS TRUE) AS fichas_completas,
    COUNT(*) FILTER (
        WHERE p.composicao_completa IS TRUE
          AND EXISTS (SELECT 1 FROM prato_ingrediente pi WHERE pi.prato_id = p.id)
          AND NOT EXISTS (
              SELECT 1 FROM prato_ingrediente pi
              JOIN ingrediente i ON i.id = pi.ingrediente_id
              WHERE pi.prato_id = p.id AND i.contem_gluten IS DISTINCT FROM FALSE
          )
    ) AS receitas_sem_gluten_pela_composicao,
    COUNT(*) FILTER (
        WHERE p.composicao_completa IS TRUE
          AND p.risco_contaminacao_cruzada IS FALSE
          AND EXISTS (SELECT 1 FROM prato_ingrediente pi WHERE pi.prato_id = p.id)
          AND NOT EXISTS (
              SELECT 1 FROM prato_ingrediente pi
              JOIN ingrediente i ON i.id = pi.ingrediente_id
              WHERE pi.prato_id = p.id AND i.contem_gluten IS DISTINCT FROM FALSE
          )
    ) AS sem_gluten_com_risco_cruzado_confirmado,
    COUNT(*) FILTER (
        WHERE p.composicao_completa IS TRUE
          AND EXISTS (SELECT 1 FROM prato_ingrediente pi WHERE pi.prato_id = p.id)
          AND NOT EXISTS (
              SELECT 1 FROM prato_ingrediente pi
              JOIN ingrediente i ON i.id = pi.ingrediente_id
              WHERE pi.prato_id = p.id AND i.contem_lactose IS DISTINCT FROM FALSE
          )
    ) AS receitas_sem_lactose_pela_composicao,
    COUNT(*) FILTER (
        WHERE p.composicao_completa IS TRUE
          AND p.risco_contaminacao_cruzada IS FALSE
          AND EXISTS (SELECT 1 FROM prato_ingrediente pi WHERE pi.prato_id = p.id)
          AND NOT EXISTS (
              SELECT 1 FROM prato_ingrediente pi
              JOIN ingrediente i ON i.id = pi.ingrediente_id
              WHERE pi.prato_id = p.id AND i.contem_lactose IS DISTINCT FROM FALSE
          )
    ) AS sem_lactose_com_risco_cruzado_confirmado
FROM prato p
WHERE p.disponivel IS TRUE;

-- Lista de candidatos por composição e status de contaminação cruzada.
SELECT p.nome, p.categoria, p.risco_contaminacao_cruzada,
       CASE WHEN p.risco_contaminacao_cruzada IS FALSE THEN 'confirmado pela cozinha'
            WHEN p.risco_contaminacao_cruzada IS TRUE THEN 'risco informado'
            ELSE 'risco desconhecido' END AS status_contaminacao
FROM prato p
WHERE p.disponivel IS TRUE
  AND p.composicao_completa IS TRUE
  AND EXISTS (SELECT 1 FROM prato_ingrediente pi WHERE pi.prato_id = p.id)
  AND NOT EXISTS (
      SELECT 1 FROM prato_ingrediente pi
      JOIN ingrediente i ON i.id = pi.ingrediente_id
      WHERE pi.prato_id = p.id AND i.contem_gluten IS DISTINCT FROM FALSE
  )
ORDER BY p.categoria, p.nome;

-- Conferência dos dois itens solicitados.
SELECT nome, categoria, preco, preco_pendente, disponivel
FROM prato
WHERE lower(nome) IN (lower('Caipirinha da Loira'), lower('Copão da Morena'))
ORDER BY nome;
