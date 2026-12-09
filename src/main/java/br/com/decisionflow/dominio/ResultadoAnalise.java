package br.com.decisionflow.dominio;

import jakarta.persistence.*;

@Entity
@Table(name = "resultado_analise")
public class ResultadoAnalise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDecisao status;

    @Column(nullable = false)
    private String justificativa;

    @OneToOne
    @JoinColumn(name = "solicitacao_id", nullable = false, unique = true)
    private SolicitacaoCredito solicitacaoCredito;

    public ResultadoAnalise() {
    }

    public ResultadoAnalise(StatusDecisao status, String justificativa, SolicitacaoCredito solicitacaoCredito) {

        validarDados(status, justificativa);

        if(status == null){
            throw new IllegalArgumentException("Argumentos invalidos");
        }

        this.status = status;
        this.justificativa = justificativa;
        this.solicitacaoCredito = solicitacaoCredito;
    }

    public Long getId() {
        return id;
    }

    public StatusDecisao getStatus() {
        return status;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public SolicitacaoCredito getSolicitacaoCredito() {
        return solicitacaoCredito;
    }

    public void atualizarResultado(
            StatusDecisao status,
            String justificativa) {
        validarDados(status, justificativa);

        this.status = status;
        this.justificativa = justificativa;
    }

    @Override
    public String toString() {
        return "ResultadoAnalise{" +
                "id=" + id +
                ", status=" + status +
                ", justificativa='" + justificativa + '\'' +
                ", solicitacaoCredito=" + solicitacaoCredito +
                '}';
    }

    private void validarDados(StatusDecisao status, String justificativa) {

        if (status == null || justificativa == null || justificativa.isBlank()) {
            throw new IllegalArgumentException("Argumentos inválidos");
        }
    }
}