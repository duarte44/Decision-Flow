package br.com.decisionflow.repository;

import br.com.decisionflow.dominio.SolicitacaoCredito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoRepository extends JpaRepository<SolicitacaoCredito, Long> {
}
