package br.com.restaurante.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

/**
 * Avaliação deixada pelo cliente, sem conta, ao finalizar o pedido: de um prato do pedido
 * ou do atendimento. Nota de 1 a 10 e nome opcional. Quando o prato é nulo, a avaliação é do
 * atendimento. Fica guardada para a gerência consultar.
 */
@Entity
@Table(name = "avaliacao_cliente")
@Check(constraints = "nota >= 1 AND nota <= 10")
public class AvaliacaoCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_cliente", length = 60)
    private String nomeCliente;

    @ManyToOne
    @JoinColumn(name = "prato_id")
    private Prato prato;

    /** Pedido finalizado ao qual a avaliação pertence. */
    @ManyToOne
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @Column(nullable = false)
    private int nota;

    @Column(length = 500)
    private String comentario;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    public boolean isAtendimento() { return prato == null; }

    public Long getId() { return id; }
    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }
    public Prato getPrato() { return prato; }
    public void setPrato(Prato prato) { this.prato = prato; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public int getNota() { return nota; }
    public void setNota(int nota) { this.nota = nota; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
