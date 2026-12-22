package br.com.decisionflow.dominio;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Entity
@Table(name = "solicitacoes_credito")
public class SolicitacaoCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal rendaMensal;
    private BigDecimal valorSolicitado;
    private Integer prazoMeses;

    @OneToOne(mappedBy = "solicitacaoCredito", cascade = CascadeType.REMOVE)
    private ResultadoAnalise resultadoAnalise;

    // Permitir que o JPA crie a entidade ao consultar o banco
    public SolicitacaoCredito() {
    }

    public SolicitacaoCredito(BigDecimal rendaMensal, BigDecimal valorSolicitado, Integer prazoMeses){

        validarDados(rendaMensal, valorSolicitado, prazoMeses);

        // Preencher renda, valor solicitado e prazo
        this.rendaMensal = rendaMensal;
        this.valorSolicitado = valorSolicitado;
        this.prazoMeses = prazoMeses;

    }

    public Long getId() {
        return id;
    }

    public BigDecimal getRendaMensal() {
        return rendaMensal;
    }

    public BigDecimal getValorSolicitado() {
        return valorSolicitado;
    }

    public Integer getPrazoMeses() {
        return prazoMeses;
    }



    public void atualizarDados(
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            Integer prazoMeses) {

        validarDados(rendaMensal, valorSolicitado, prazoMeses);

        // Preencher renda, valor solicitado e prazo
        this.rendaMensal = rendaMensal;
        this.valorSolicitado = valorSolicitado;
        this.prazoMeses = prazoMeses;
    }

    public void atualizarDadosParcialmente(
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            Integer prazoMeses) {

        // Substituir os nulos pelos valores atuais antes de validar o conjunto completo.
        atualizarDados(
                rendaMensal != null ? rendaMensal : this.rendaMensal,
                valorSolicitado != null ? valorSolicitado : this.valorSolicitado,
                prazoMeses != null ? prazoMeses : this.prazoMeses
        );
    }

    public void vincularResultado(ResultadoAnalise resultadoAnalise) {
        // Associar o resultado à solicitação em memória
        this.resultadoAnalise = resultadoAnalise;
    }


    @Override
    public String toString() {
        return "SolicitacaoCredito{" +
                "id = '" + id + '\'' +
                ", rendaMensal = " + rendaMensal +
                ", valorSolicitado = " + valorSolicitado +
                ", prazoMeses = " + prazoMeses +
                '}';
    }

    private void validarDados(BigDecimal renda, BigDecimal valorSolicitado, Integer prazoMeses) {
        if (renda == null  || renda.compareTo(BigDecimal.ZERO) <= 0 ||
            valorSolicitado == null || valorSolicitado.compareTo(BigDecimal.ZERO) <=0 ||
                prazoMeses == null || prazoMeses <= 0) {
            throw new IllegalArgumentException("Argumentos inválidos");
        }
    }
}