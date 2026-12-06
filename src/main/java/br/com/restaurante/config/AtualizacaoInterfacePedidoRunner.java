package br.com.restaurante.config;

import br.com.restaurante.repository.PratoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Migração aditiva v4: guarda o nome opcional informado no pedido e troca
 * somente a referência antiga da foto do Copão da Morena.
 */
@Component
@Order(4)
public class AtualizacaoInterfacePedidoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AtualizacaoInterfacePedidoRunner.class);
    private static final String VERSAO = "2026-12-03-pedidos-nome-cliente-copao-jpeg-v4";

    private final JdbcTemplate jdbcTemplate;
    private final PratoRepository pratoRepository;

    public AtualizacaoInterfacePedidoRunner(JdbcTemplate jdbcTemplate, PratoRepository pratoRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.pratoRepository = pratoRepository;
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

        // Seguro para bancos existentes: não remove nem altera pedidos já cadastrados.
        jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS nome_cliente VARCHAR(120)");

        // Atualiza apenas a referência antiga do Copão; respeita eventual foto personalizada.
        pratoRepository.findByNomeIgnoreCase("Copão da Morena").ifPresent(prato -> {
            String fotoAtual = prato.getFotoUrl();
            if (fotoAtual == null || fotoAtual.isBlank()
                    || fotoAtual.contains("copao-da-morena.webp")) {
                prato.setFotoUrl("/images/copao-da-morena.jpeg");
                pratoRepository.save(prato);
            }
        });

        jdbcTemplate.update("INSERT INTO ohmelete_schema_migration(version) VALUES (?)", VERSAO);
        log.info("Atualização v4 aplicada: nome opcional do cliente em pedidos e foto local do Copão da Morena.");
    }
}
