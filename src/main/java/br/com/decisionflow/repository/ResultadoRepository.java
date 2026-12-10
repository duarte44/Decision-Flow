package br.com.decisionflow.repository;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ResultadoRepository extends JpaRepository<ResultadoAnalise, Long> {

    // Buscar o resultado pelo ID da solicitação, não pelo ID do resultado
    @Query("SELECT r FROM ResultadoAnalise r WHERE r.solicitacaoCredito.id = :id")
    Optional<ResultadoAnalise> buscaPorId(@Param("id") Long id);
}
