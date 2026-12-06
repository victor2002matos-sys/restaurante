package br.com.restaurante.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Token de recuperação de senha para clientes e funcionários. */
@Entity
public class RecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 11)
    private String cpf;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_expiracao", nullable = false)
    private LocalDateTime dataExpiracao;

    @Column(name = "usado")
    private boolean usado = false;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo; // "CLIENTE" ou "FUNCIONARIO"

    public RecuperacaoSenha() {}

    public RecuperacaoSenha(String cpf, String tipo) {
        this.cpf = cpf;
        this.tipo = tipo;
        this.token = java.util.UUID.randomUUID().toString().replace("-", "");
        this.dataCriacao = LocalDateTime.now();
        this.dataExpiracao = LocalDateTime.now().plusHours(2); // Expira em 2 horas
    }

    public boolean isValido() {
        return !usado && LocalDateTime.now().isBefore(dataExpiracao);
    }

    public void marcarComoUsado() {
        this.usado = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    public LocalDateTime getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDateTime dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}