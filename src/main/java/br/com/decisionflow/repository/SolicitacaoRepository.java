package br.com.decisionflow.repository;

import br.com.decisionflow.dominio.SolicitacaoCredito;
import org.springframework.data.jpa.repository.JpaRepository;

// Operações de persistência das solicitações, herdadas de JpaRepository.
public interface SolicitacaoRepository extends JpaRepository<SolicitacaoCredito, Long> {
}
