package br.com.decisionflow.service;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.exception.SolicitacaoNaoEncontradaException;
import br.com.decisionflow.repository.ResultadoRepository;
import br.com.decisionflow.repository.SolicitacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
public class SolicitacaoService {
    private final SolicitacaoRepository solicitacaoRepository;
    private final ResultadoRepository resultadoRepository;
    private final MotorDeDecisao motorDeDecisao;

    public SolicitacaoService(SolicitacaoRepository solicitacaoRepository, ResultadoRepository resultadoRepository, MotorDeDecisao motorDeDecisao) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.resultadoRepository = resultadoRepository;
        this.motorDeDecisao = motorDeDecisao;
    }

    @Transactional
    public ResultadoResponseDTO processarSolicitacao(SolicitacaoRequestDTO solicitacaoCreditoDTO) {
        SolicitacaoCredito solicitacaoSalva =
                solicitacaoRepository.save(converteSolicitacaoDeDTO(solicitacaoCreditoDTO));

        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoSalva);

        ResultadoAnalise resultadoSalvo =
                resultadoRepository.save(resultado);

        return converteResultadoParaDTO(resultadoSalvo);
    }

    public List<ResultadoResponseDTO> listarSolicitacoes() {
        return converteParaListaDTO(resultadoRepository.findAll());
    }

    public ResultadoResponseDTO buscarPorId(Long id) {
        return resultadoRepository.buscaPorId(id)
                .map(this::converteResultadoParaDTO)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

    }

    @Transactional
    public ResultadoResponseDTO atualizarSolicitacao(
            Long id,
            SolicitacaoRequestDTO dto) {

        SolicitacaoCredito solicitacaoAntiga = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(
                        "Solicitação não encontrada"));

        solicitacaoAntiga.atualizarDados(dto.rendaMensal(), dto.valorSolicitado(), dto.prazoMeses());

        var resultadoAnalise = reanalisarSolicitacao(solicitacaoAntiga);

        return resultadoAnalise;

    }

    @Transactional
    public ResultadoResponseDTO atualizarSolicitacaoParcialmente(
            Long id,
            SolicitacaoPatchDTO dto) {

        // Buscar a solicitação existente
        SolicitacaoCredito solicitacaoCredito = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

        // Atualizar parcialmente os dados
        solicitacaoCredito.atualizarDadosParcialmente(dto.rendaMensal(), dto.valorSolicitado(), dto.prazoMeses());

        // Nova chamada ao motor
        var resultadoAnalise = reanalisarSolicitacao(solicitacaoCredito);

        return resultadoAnalise;
    }

    private ResultadoResponseDTO reanalisarSolicitacao(
            SolicitacaoCredito solicitacaoCredito) {

        // Executar o motor de decisão

        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoCredito);

        // Buscar o resultado existente
        var resultadoAntigo = resultadoRepository.buscaPorId(solicitacaoCredito.getId())
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(
                        "Solicitação não encontrada"));

        // Atualizar status e justificativa
        resultadoAntigo.atualizarResultado(resultado.getStatus(), resultado.getJustificativa());

        // Retornar o DTO atualizado
        return converteResultadoParaDTO(resultadoAntigo);
    }

    private SolicitacaoCredito converteSolicitacaoDeDTO(SolicitacaoRequestDTO solicitacaoRequestDTO) {
        return new SolicitacaoCredito(solicitacaoRequestDTO.rendaMensal(), solicitacaoRequestDTO.valorSolicitado(), solicitacaoRequestDTO.prazoMeses());
    }

    private ResultadoResponseDTO converteResultadoParaDTO(ResultadoAnalise resultadoAnalise) {
        return new ResultadoResponseDTO(resultadoAnalise.getId(), resultadoAnalise.getSolicitacaoCredito().getId(), resultadoAnalise.getStatus(), resultadoAnalise.getJustificativa());
    }

    private List<ResultadoResponseDTO> converteParaListaDTO(List<ResultadoAnalise> listarSolicitacoes) {
        return listarSolicitacoes.stream()
                .map(r -> converteResultadoParaDTO(r))
                .toList();
    }

}
