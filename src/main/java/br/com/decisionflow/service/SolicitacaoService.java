package br.com.decisionflow.service;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.exception.SolicitacaoNaoEncontradaException;
import br.com.decisionflow.repository.ResultadoRepository;
import br.com.decisionflow.repository.SolicitacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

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
        // A transação evita que uma falha na análise deixe uma solicitação sem resultado.
        SolicitacaoCredito solicitacaoSalva =
                solicitacaoRepository.save(converteSolicitacaoDeDTO(solicitacaoCreditoDTO));

        // Executar o motor de decisão
        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoSalva);

        // Salvar o resultado da análise
        ResultadoAnalise resultadoSalvo =
                resultadoRepository.save(resultado);

        // O resultado já contém a chave estrangeira. Aqui sincronizamos o outro lado da relação em memória.
        solicitacaoSalva.vincularResultado(resultadoSalvo);

        // Retornar o resultado no formato de resposta da API
        return converteResultadoParaDTO(resultadoSalvo);
    }

    @Transactional(readOnly = true)
    public Page<ResultadoResponseDTO> listarSolicitacoes(Pageable pageable, StatusDecisao statusDecisao, BigDecimal rendaMinima) {

        // Aplicar os filtros opcionais de status e renda mínima na mesma consulta paginada
        Page<ResultadoAnalise> resultados = resultadoRepository.buscarComFiltros(statusDecisao, rendaMinima, pageable);

        // Converter os resultados para DTOs, mantendo os dados de paginação
        return resultados.map(this::converteResultadoParaDTO);
    }

    @Transactional(readOnly = true)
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
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

        // Excluir a solicitação e o resultado associado por cascata
        solicitacaoRepository.delete(solicitacaoCredito);
    }

    private ResultadoResponseDTO reanalisarSolicitacao(
            SolicitacaoCredito solicitacaoCredito) {

        // Executar o motor de decisão
        ResultadoAnalise resultado =
                motorDeDecisao.analise(solicitacaoCredito);

        // Cada solicitação admite um único resultado. A reanálise preserva o ID desse registro.
        var resultadoAntigo = resultadoRepository.buscaPorId(solicitacaoCredito.getId())
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(
                        "Solicitação não encontrada"));

        // O JPA detecta as alterações na entidade gerenciada e as grava ao concluir a transação.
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


}
