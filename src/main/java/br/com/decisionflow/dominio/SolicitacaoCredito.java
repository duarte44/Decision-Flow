package br.com.decisionflow.dominio;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "solicitacoes_credito")
public class SolicitacaoCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal rendaMensal;
    private BigDecimal valorSolicitado;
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