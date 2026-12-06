package br.com.restaurante.repository;

import br.com.restaurante.domain.RecuperacaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecuperacaoSenhaRepository extends JpaRepository<RecuperacaoSenha, Long> {

    Optional<RecuperacaoSenha> findByToken(String token);

    List<RecuperacaoSenha> findByCpfAndUsadoFalse(String cpf);

    @Modifying
    @Transactional
    @Query("DELETE FROM RecuperacaoSenha r WHERE r.cpf = :cpf AND r.usado = false")
    void deleteByCpfAndUsadoFalse(String cpf);

    @Modifying
    @Transactional
    @Query("DELETE FROM RecuperacaoSenha r WHERE r.dataExpiracao < :agora")
    void deleteExpired(LocalDateTime agora);
}