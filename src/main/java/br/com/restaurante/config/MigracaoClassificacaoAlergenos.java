package br.com.restaurante.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.List;

/**
 * Migração única para transformar os antigos false (valores padrão sem classificação)
 * em NULL/desconhecido. Valores true existentes são preservados.
 * Executa apenas no PostgreSQL e registra a versão para nunca sobrescrever classificações feitas depois.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MigracaoClassificacaoAlergenos implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigracaoClassificacaoAlergenos.class);
    private static final String VERSAO = "2026-12-02-classificacao-tri-state-v1";
    private static final List<String> COLUNAS_LEGADAS = List.of(
            "vegano", "vegetariano", "contem_gluten", "contem_lactose", "contem_leite",
            "contem_ovos", "contem_soja", "contem_amendoim", "contem_castanhas",
            "contem_peixes", "contem_crustaceos"
    );

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final PasswordEncoder passwordEncoder;

    public MigracaoClassificacaoAlergenos(JdbcTemplate jdbcTemplate, DataSource dataSource, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql")) {
                log.info("Migração de classificação alimentar ignorada fora do PostgreSQL.");
                return;
            }
        }

        // Bancos criados antes da V4 têm clientes sem senha. Eles recebem a mesma senha
        // dos dados de exemplo (123456), para que o login de cliente funcione também nesses bancos.
        int semSenha = jdbcTemplate.update("UPDATE cliente SET senha = ? WHERE senha IS NULL",
                passwordEncoder.encode("123456"));
        if (semSenha > 0) {
            log.warn("{} cliente(s) de uma versão antiga estavam sem senha e receberam a senha padrão 123456.", semSenha);
        }

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS ohmelete_schema_migration (version VARCHAR(100) PRIMARY KEY, applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        Long aplicada = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ohmelete_schema_migration WHERE version = ?", Long.class, VERSAO);
        if (aplicada != null && aplicada > 0L) return;

        for (String coluna : COLUNAS_LEGADAS) {
            jdbcTemplate.execute("ALTER TABLE ingrediente ALTER COLUMN " + coluna + " DROP NOT NULL");
            jdbcTemplate.update("UPDATE ingrediente SET " + coluna + " = NULL WHERE " + coluna + " = FALSE");
        }
        // Versões antigas do semeador gravavam a senha dos clientes de demonstração sem BCrypt.
        // Converte somente valores que ainda não parecem hashes BCrypt, preservando os hashes existentes.
        for (String tabela : List.of("cliente", "funcionario")) {
            List<java.util.Map<String, Object>> contas = jdbcTemplate.queryForList(
                    "SELECT cpf, senha FROM " + tabela + " WHERE senha IS NOT NULL");
            for (java.util.Map<String, Object> conta : contas) {
                String cpf = String.valueOf(conta.get("cpf"));
                String senha = String.valueOf(conta.get("senha"));
                if (!senha.startsWith("$2") && !senha.isBlank()) {
                    jdbcTemplate.update("UPDATE " + tabela + " SET senha = ? WHERE cpf = ?",
                            passwordEncoder.encode(senha), cpf);
                }
            }
        }

        jdbcTemplate.update("INSERT INTO ohmelete_schema_migration(version) VALUES (?)", VERSAO);
        log.warn("Classificações antigas false foram convertidas para desconhecido (NULL), e senhas legadas sem BCrypt foram protegidas. Revise os ingredientes no painel administrativo antes de confiar nos filtros alimentares.");
    }
}
