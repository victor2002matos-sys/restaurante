package br.com.restaurante.repository;

import br.com.restaurante.domain.AvaliacaoCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AvaliacaoClienteRepository extends JpaRepository<AvaliacaoCliente, Long> {

    List<AvaliacaoCliente> findAllByOrderByDataHoraDesc();

    boolean existsByPedidoId(Long pedidoId);

    @Query("select avg(a.nota) from AvaliacaoCliente a where a.prato is null")
    Double mediaAtendimento();

    @Query("select count(a) from AvaliacaoCliente a where a.prato is null")
    long totalAtendimento();

    /** Linhas [nome do prato, média, quantidade], da melhor para a pior média. */
    @Query("select a.prato.nome, avg(a.nota), count(a) from AvaliacaoCliente a where a.prato is not null "
            + "group by a.prato.nome order by avg(a.nota) desc, a.prato.nome")
    List<Object[]> mediasPorPrato();
}
