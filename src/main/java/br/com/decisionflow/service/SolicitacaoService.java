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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        // Criar e salvar a solicitação com os dados recebidos
        SolicitacaoCredito solicitacaoSalva =
                solicitacaoRepository.save(converteSolicitacaoDeDTO(solicitacaoCreditoDTO));

        // Executar o motor de decisão
        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoSalva);

        // Salvar o resultado da análise
        ResultadoAnalise resultadoSalvo =
                resultadoRepository.save(resultado);

        // Vincular o resultado à solicitação
        solicitacaoSalva.vincularResultado(resultadoSalvo);

        // Retornar o resultado no formato de resposta da API
        return converteResultadoParaDTO(resultadoSalvo);
    }

    public Page<ResultadoResponseDTO> listarSolicitacoes(Pageable pageable) {

        // Buscar a página de resultados com a ordenação solicitada
        return resultadoRepository.findAll(pageable)
                // Converter os resultados para DTOs, mantendo os dados de paginação
                .map(this::converteResultadoParaDTO);
    }

    public ResultadoResponseDTO buscarPorId(Long id) {
        // Buscar o resultado pelo ID da solicitação ou informar que não foi encontrado
        return resultadoRepository.buscaPorId(id)
                .map(this::converteResultadoParaDTO)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

    }

    @Transactional
    public ResultadoResponseDTO atualizarSolicitacao(
            Long id,
            SolicitacaoRequestDTO dto) {

        // Buscar a solicitação existente
        SolicitacaoCredito solicitacaoAntiga = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(
                        "Solicitação não encontrada"));

        // Substituir renda, valor solicitado e prazo pelos dados recebidos
        solicitacaoAntiga.atualizarDados(dto.rendaMensal(), dto.valorSolicitado(), dto.prazoMeses());

        // Reanalisar a solicitação com os dados atualizados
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

        // Atualizar apenas os dados informados
        solicitacaoCredito.atualizarDadosParcialmente(dto.rendaMensal(), dto.valorSolicitado(), dto.prazoMeses());

        // Reanalisar a solicitação com os dados atualizados
        var resultadoAnalise = reanalisarSolicitacao(solicitacaoCredito);

        return resultadoAnalise;
    }

    @Transactional
    public void excluirSolicitacao(Long id) {

        // Buscar a solicitação existente
        SolicitacaoCredito solicitacaoCredito = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitaçao näo encontrada"));

        // Excluir a solicitação e o resultado associado por cascata
        solicitacaoRepository.delete(solicitacaoCredito);
    }

    private ResultadoResponseDTO reanalisarSolicitacao(
            SolicitacaoCredito solicitacaoCredito) {

        // Executar o motor de decisão
        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoCredito);

        // Buscar o resultado existente pelo ID da solicitação
        var resultadoAntigo = resultadoRepository.buscaPorId(solicitacaoCredito.getId())
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(
                        "Solicitação não encontrada"));

        // Atualizar status e justificativa do resultado existente na transação
        resultadoAntigo.atualizarResultado(resultado.getStatus(), resultado.getJustificativa());

        // Retornar o resultado no formato de resposta da API
        return converteResultadoParaDTO(resultadoAntigo);
    }

    private SolicitacaoCredito converteSolicitacaoDeDTO(SolicitacaoRequestDTO solicitacaoRequestDTO) {
        // Converter os dados de entrada em uma solicitação de crédito
        return new SolicitacaoCredito(solicitacaoRequestDTO.rendaMensal(), solicitacaoRequestDTO.valorSolicitado(), solicitacaoRequestDTO.prazoMeses());
    }

    private ResultadoResponseDTO converteResultadoParaDTO(ResultadoAnalise resultadoAnalise) {
        // Montar a resposta com os IDs, o status e a justificativa da análise
        return new ResultadoResponseDTO(resultadoAnalise.getId(), resultadoAnalise.getSolicitacaoCredito().getId(), resultadoAnalise.getStatus(), resultadoAnalise.getJustificativa());
    }

    private List<ResultadoResponseDTO> converteParaListaDTO(List<ResultadoAnalise> listarSolicitacoes) {
        // Converter cada resultado para o formato de resposta da API
        return listarSolicitacoes.stream()
                .map(r -> converteResultadoParaDTO(r))
                .toList();
    }

}
