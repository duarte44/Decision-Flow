package br.com.decisionflow.repository;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ResultadoRepository extends JpaRepository<ResultadoAnalise, Long> {

    // Buscar o resultado pelo ID da solicitação, não pelo ID do resultado
    @Query("SELECT r FROM ResultadoAnalise r WHERE r.solicitacaoCredito.id = :id")
    Optional<ResultadoAnalise> buscaPorId(@Param("id") Long id);

    Page<ResultadoAnalise> findByStatus(StatusDecisao status, Pageable pageable);

    // Ignorar filtros nulos e combinar os informados; comparar a renda da solicitação incluindo o limite
    @Query("""
        SELECT r FROM ResultadoAnalise r
        JOIN r.solicitacaoCredito s
        WHERE (:status IS NULL OR r.status = :status)
        AND (:rendaMinima IS NULL OR s.rendaMensal >= :rendaMinima)
        """)
    Page<ResultadoAnalise> buscarComFiltros(@Param("status") StatusDecisao status, @Param("rendaMinima") BigDecimal rendaMinima, Pageable pageable
    );
}
