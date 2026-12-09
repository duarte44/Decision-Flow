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

    @NotNull(message = "Renda deve ter valor positivo")
    @Positive
    private BigDecimal rendaMensal;

    @NotNull(message = "Valor solicitado deve ter valor positivo")
    @Positive
    private BigDecimal valorSolicitado;

    @NotNull(message = "Prazo em meses deve ter valor positivo")
    @Positive
    private int prazoMeses;

    public SolicitacaoCredito() {
    }

    public SolicitacaoCredito(BigDecimal rendaMensal, BigDecimal valorSolicitado, int prazoMeses){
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

    public int getPrazoMeses() {
        return prazoMeses;
    }



    public void atualizarDados(
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            int prazoMeses) {

        this.rendaMensal = rendaMensal;
        this.valorSolicitado = valorSolicitado;
        this.prazoMeses = prazoMeses;
    }

    public void atualizarDadosParcialmente(
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            Integer prazoMeses) {

        atualizarDados(
                rendaMensal != null ? rendaMensal : this.rendaMensal,
                valorSolicitado != null ? valorSolicitado : this.valorSolicitado,
                prazoMeses != null ? prazoMeses : this.prazoMeses
        );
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
}