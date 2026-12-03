package br.com.decisionflow.repository;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoRepository extends JpaRepository<ResultadoAnalise, Long> {
}
