package br.com.decisionflow.service;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.exception.SolicitacaoNaoEncontradaException;
import br.com.decisionflow.repository.ResultadoRepository;
import br.com.decisionflow.repository.SolicitacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
                solicitacaoRepository.save(converteDeDTO(solicitacaoCreditoDTO));

        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoSalva);

        ResultadoAnalise resultadoSalvo =
                resultadoRepository.save(resultado);

        return converteParaDTO(resultadoSalvo);
    }

    public List<ResultadoResponseDTO> listarSolicitacoes() {
        return converteParaListaDTO(resultadoRepository.findAll());
    }

    public ResultadoResponseDTO buscarPorId(Long id) {
        return resultadoRepository.buscaPorId(id)
                .map(this::converteParaDTO)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

    }

    private SolicitacaoCredito converteDeDTO(SolicitacaoRequestDTO solicitacaoRequestDTO){
        return new SolicitacaoCredito(solicitacaoRequestDTO.rendaMensal(), solicitacaoRequestDTO.valorSolicitado(), solicitacaoRequestDTO.prazoMeses());
    }

    private ResultadoResponseDTO converteParaDTO(ResultadoAnalise resultadoAnalise){
        return new ResultadoResponseDTO(resultadoAnalise.getId(), resultadoAnalise.getSolicitacaoCredito().getId(), resultadoAnalise.getStatus(), resultadoAnalise.getJustificativa());
    }

    private List<ResultadoResponseDTO> converteParaListaDTO(List<ResultadoAnalise> listarSolicitacoes){
        return listarSolicitacoes.stream()
                .map(r -> converteParaDTO(r))
                .toList();
    }

}
