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
    private Integer prazoMeses;

    // Lado inverso da relação: a chave estrangeira fica em ResultadoAnalise, e a exclusão remove também o resultado
    @OneToOne(mappedBy = "solicitacaoCredito", cascade = CascadeType.REMOVE)
    private ResultadoAnalise resultadoAnalise;

    // Permitir que o JPA crie a entidade ao consultar o banco
    public SolicitacaoCredito() {
    }

    public SolicitacaoCredito(BigDecimal rendaMensal, BigDecimal valorSolicitado, Integer prazoMeses){

        // Validar os dados antes de preencher a solicitação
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

        // Validar antes de alterar, para preservar os dados atuais se algum valor for inválido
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
        // Rejeitar renda, valor solicitado ou prazo nulo, zerado ou negativo
        if (renda == null  || renda.compareTo(BigDecimal.ZERO) <= 0 ||
            valorSolicitado == null || valorSolicitado.compareTo(BigDecimal.ZERO) <=0 ||
                prazoMeses == null || prazoMeses <= 0) {
            throw new IllegalArgumentException("Argumentos inválidos");
        }
    }
}
