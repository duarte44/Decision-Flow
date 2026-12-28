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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @InjectMocks
    private SolicitacaoService service;

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @Mock
    private ResultadoRepository resultadoRepository;

    @Mock
    private MotorDeDecisao motorDeDecisao;

    // Informar que a solicitação não existe quando a busca não encontra resultado
    @Test
    void deveLancarExcecaoQuandoSolicitacaoNaoExiste() {
        // Arrange
        when(resultadoRepository.buscaPorId(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SolicitacaoNaoEncontradaException.class,
                () -> service.buscarPorId(99L));
    }

    // Salvar a solicitação, analisá-la e salvar o resultado devolvido pelo motor
    @Test
    void deveSalvarSolicitacaoEResultado() {

        // Arrange
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );

        SolicitacaoCredito solicitacaoCredito = new SolicitacaoCredito(
                dto.rendaMensal(),
                dto.valorSolicitado(),
                dto.prazoMeses()
        );

        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "Solicitação encaminhada para análise manual",
                solicitacaoCredito
        );

        when(solicitacaoRepository.save(any(SolicitacaoCredito.class)))
                .thenReturn(solicitacaoCredito);

        when(motorDeDecisao.analise(solicitacaoCredito))
                .thenReturn(resultadoAnalise);

        when(resultadoRepository.save(resultadoAnalise))
                .thenReturn(resultadoAnalise);

        // Act
        ResultadoResponseDTO resultado = service.processarSolicitacao(dto);

        // Assert
        then(solicitacaoRepository).should()
                .save(any(SolicitacaoCredito.class));

        then(motorDeDecisao).should()
                .analise(solicitacaoCredito);

        then(resultadoRepository).should()
                .save(resultadoAnalise);

        assertEquals(StatusDecisao.ANALISE_MANUAL, resultado.status());
        assertEquals(resultadoAnalise.getJustificativa(), resultado.justificativa());
    }

    // Substituir os dados da solicitação e atualizar o resultado existente com a nova análise
    @Test
    void deveAtualizarSolicitacaoEReanalisarResultado() {

        // Arrange
        Long id = 1L;

        SolicitacaoCredito solicitacaoExistente = new SolicitacaoCredito(
                new BigDecimal("2000"),
                new BigDecimal("10000"),
                5
        );

        ReflectionTestUtils.setField(solicitacaoExistente, "id", id);

        ResultadoAnalise resultadoExistente = new ResultadoAnalise(
                StatusDecisao.REPROVADA,
                "Solicitação reprovada",
                solicitacaoExistente
        );

        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("6000"),
                new BigDecimal("4000"),
                12
        );

        ResultadoAnalise novoResultado = new ResultadoAnalise(
                StatusDecisao.APROVADA,
                "Solicitação aprovada",
                solicitacaoExistente
        );

        when(solicitacaoRepository.findById(id))
                .thenReturn(Optional.of(solicitacaoExistente));

        when(motorDeDecisao.analise(solicitacaoExistente))
                .thenReturn(novoResultado);

        when(resultadoRepository.buscaPorId(id))
                .thenReturn(Optional.of(resultadoExistente));

        // Act
        ResultadoResponseDTO resultado = service.atualizarSolicitacao(id, dto);

        // Assert
        then(solicitacaoRepository).should().findById(id);

        then(motorDeDecisao).should().analise(solicitacaoExistente);

        then(resultadoRepository).should().buscaPorId(id);

        assertEquals(dto.rendaMensal(), solicitacaoExistente.getRendaMensal());
        assertEquals(dto.valorSolicitado(), solicitacaoExistente.getValorSolicitado());
        assertEquals(dto.prazoMeses(), solicitacaoExistente.getPrazoMeses());

        assertEquals(StatusDecisao.APROVADA, resultadoExistente.getStatus());
        assertEquals(novoResultado.getJustificativa(), resultadoExistente.getJustificativa());

        assertEquals(StatusDecisao.APROVADA, resultado.status());
        assertEquals(novoResultado.getJustificativa(), resultado.justificativa());
    }

    // Conferir os dados enviados ao repositório, os IDs da resposta e o vínculo entre solicitação e resultado
    @Test
    void deveSalvarSolicitacaoComDadosDoDtoERetornarIds() {
        // Arrange
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("3000"), new BigDecimal("6000"), 5);
        SolicitacaoCredito solicitacaoSalva = criarSolicitacao(1L);
        ResultadoAnalise resultadoAnalisado = criarResultado(null, StatusDecisao.APROVADA, solicitacaoSalva);
        ResultadoAnalise resultadoSalvo = criarResultado(10L, StatusDecisao.APROVADA, solicitacaoSalva);

        when(solicitacaoRepository.save(any(SolicitacaoCredito.class))).thenReturn(solicitacaoSalva);
        when(motorDeDecisao.analise(solicitacaoSalva)).thenReturn(resultadoAnalisado);
        when(resultadoRepository.save(resultadoAnalisado)).thenReturn(resultadoSalvo);

        // Act
        ResultadoResponseDTO resposta = service.processarSolicitacao(dto);

        // Assert
        // Capturar a solicitação criada pelo serviço para conferir a conversão do DTO
        ArgumentCaptor<SolicitacaoCredito> captor = ArgumentCaptor.forClass(SolicitacaoCredito.class);
        then(solicitacaoRepository).should().save(captor.capture());
        assertEquals(dto.rendaMensal(), captor.getValue().getRendaMensal());
        assertEquals(dto.valorSolicitado(), captor.getValue().getValorSolicitado());
        assertEquals(dto.prazoMeses(), captor.getValue().getPrazoMeses());

        assertEquals(10L, resposta.id());
        assertEquals(1L, resposta.idSolicitacao());
        assertSame(resultadoSalvo, ReflectionTestUtils.getField(solicitacaoSalva, "resultadoAnalise"));
    }

    // A validação do domínio deve impedir qualquer acesso aos repositórios e ao motor
    @Test
    void naoDeveSalvarNadaQuandoDadosDaSolicitacaoSaoInvalidos() {
        // Arrange
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                BigDecimal.ZERO, new BigDecimal("6000"), 5);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.processarSolicitacao(dto));

        verifyNoInteractions(solicitacaoRepository, motorDeDecisao, resultadoRepository);
    }

    // A busca usa o ID da solicitação, que pode ser diferente do ID do resultado
    @Test
    void deveBuscarResultadoPorIdDaSolicitacao() {
        // Arrange
        ResultadoAnalise resultado = criarResultado(10L, StatusDecisao.APROVADA, criarSolicitacao(1L));
        when(resultadoRepository.buscaPorId(1L)).thenReturn(Optional.of(resultado));

        // Act
        ResultadoResponseDTO resposta = service.buscarPorId(1L);

        // Assert
        assertEquals(new ResultadoResponseDTO(
                10L, 1L, StatusDecisao.APROVADA, "Justificativa APROVADA"), resposta);
    }

    // Repassar os filtros ao repositório e preservar os metadados ao converter a página para DTOs
    @Test
    void deveListarComFiltrosEManterDadosDaPaginacao() {
        // Arrange
        Pageable pageable = PageRequest.of(1, 2);
        BigDecimal rendaMinima = new BigDecimal("2500");
        ResultadoAnalise primeiro = criarResultado(10L, StatusDecisao.APROVADA, criarSolicitacao(1L));
        ResultadoAnalise segundo = criarResultado(20L, StatusDecisao.APROVADA, criarSolicitacao(2L));
        when(resultadoRepository.buscarComFiltros(StatusDecisao.APROVADA, rendaMinima, pageable))
                .thenReturn(new PageImpl<>(List.of(primeiro, segundo), pageable, 5));

        // Act
        Page<ResultadoResponseDTO> pagina =
                service.listarSolicitacoes(pageable, StatusDecisao.APROVADA, rendaMinima);

        // Assert
        assertEquals(List.of(
                new ResultadoResponseDTO(10L, 1L, StatusDecisao.APROVADA, "Justificativa APROVADA"),
                new ResultadoResponseDTO(20L, 2L, StatusDecisao.APROVADA, "Justificativa APROVADA")
        ), pagina.getContent());
        assertEquals(pageable, pagina.getPageable());
        assertEquals(5, pagina.getTotalElements());
        assertEquals(3, pagina.getTotalPages());
    }

    // Filtros ausentes chegam ao repositório como nulos
    @Test
    void deveRetornarPaginaVaziaQuandoNaoHaResultadosSemFiltros() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(resultadoRepository.buscarComFiltros(null, null, pageable))
                .thenReturn(Page.empty(pageable));

        // Act
        Page<ResultadoResponseDTO> pagina = service.listarSolicitacoes(pageable, null, null);

        // Assert
        assertTrue(pagina.isEmpty());
        then(resultadoRepository).should().buscarComFiltros(null, null, pageable);
    }

    // Interromper a atualização antes da análise quando a solicitação não existe
    @Test
    void deveLancarExcecaoAoAtualizarSolicitacaoInexistente() {
        // Arrange
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("6000"), new BigDecimal("4000"), 12);
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SolicitacaoNaoEncontradaException.class,
                () -> service.atualizarSolicitacao(99L, dto));

        verifyNoInteractions(motorDeDecisao, resultadoRepository);
    }

    // Dados inválidos não devem alterar a solicitação nem acionar o motor
    @Test
    void naoDeveReanalisarQuandoDadosDaAtualizacaoSaoInvalidos() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao(1L);
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("6000"), new BigDecimal("4000"), 0);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.atualizarSolicitacao(1L, dto));

        assertEquals(new BigDecimal("3000"), solicitacao.getRendaMensal());
        verifyNoInteractions(motorDeDecisao, resultadoRepository);
    }

    // A reanálise exige um resultado já existente para atualizar
    @Test
    void deveLancarExcecaoQuandoSolicitacaoAtualizadaNaoPossuiResultado() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao(1L);
        SolicitacaoRequestDTO dto = new SolicitacaoRequestDTO(
                new BigDecimal("6000"), new BigDecimal("4000"), 12);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));
        when(motorDeDecisao.analise(solicitacao))
                .thenReturn(criarResultado(null, StatusDecisao.APROVADA, solicitacao));
        when(resultadoRepository.buscaPorId(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SolicitacaoNaoEncontradaException.class,
                () -> service.atualizarSolicitacao(1L, dto));
    }

    // Campos nulos mantêm os valores atuais, e a reanálise atualiza o mesmo registro de resultado
    @Test
    void deveAtualizarApenasCamposInformadosEPreservarIdDoResultado() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao(1L);
        ResultadoAnalise resultadoExistente = criarResultado(10L, StatusDecisao.REPROVADA, solicitacao);
        SolicitacaoPatchDTO dto = new SolicitacaoPatchDTO(new BigDecimal("9000"), null, null);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));
        when(motorDeDecisao.analise(solicitacao))
                .thenReturn(criarResultado(null, StatusDecisao.APROVADA, solicitacao));
        when(resultadoRepository.buscaPorId(1L)).thenReturn(Optional.of(resultadoExistente));

        // Act
        ResultadoResponseDTO resposta = service.atualizarSolicitacaoParcialmente(1L, dto);

        // Assert
        assertEquals(new BigDecimal("9000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("6000"), solicitacao.getValorSolicitado());
        assertEquals(5, solicitacao.getPrazoMeses());
        assertEquals(StatusDecisao.APROVADA, resultadoExistente.getStatus());
        assertEquals(new ResultadoResponseDTO(
                10L, 1L, StatusDecisao.APROVADA, "Justificativa APROVADA"), resposta);
    }

    // Interromper a atualização parcial antes da análise quando a solicitação não existe
    @Test
    void deveLancarExcecaoAoAtualizarParcialmenteSolicitacaoInexistente() {
        // Arrange
        SolicitacaoPatchDTO dto = new SolicitacaoPatchDTO(new BigDecimal("9000"), null, null);
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SolicitacaoNaoEncontradaException.class,
                () -> service.atualizarSolicitacaoParcialmente(99L, dto));

        verifyNoInteractions(motorDeDecisao, resultadoRepository);
    }

    // Um valor inválido na atualização parcial preserva os dados e não aciona o motor
    @Test
    void naoDeveReanalisarQuandoDadosDaAtualizacaoParcialSaoInvalidos() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao(1L);
        SolicitacaoPatchDTO dto = new SolicitacaoPatchDTO(null, new BigDecimal("-1"), null);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.atualizarSolicitacaoParcialmente(1L, dto));

        assertEquals(new BigDecimal("6000"), solicitacao.getValorSolicitado());
        verifyNoInteractions(motorDeDecisao, resultadoRepository);
    }

    // Excluir pelo repositório a mesma solicitação encontrada na busca
    @Test
    void deveExcluirSolicitacaoExistente() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao(1L);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        // Act
        service.excluirSolicitacao(1L);

        // Assert
        verify(solicitacaoRepository).delete(solicitacao);
    }

    // Não acionar a exclusão quando a solicitação não existe
    @Test
    void deveLancarExcecaoAoExcluirSolicitacaoInexistente() {
        // Arrange
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SolicitacaoNaoEncontradaException.class,
                () -> service.excluirSolicitacao(99L));

        verify(solicitacaoRepository, never()).delete(any(SolicitacaoCredito.class));
    }

    // Criar uma solicitação válida e preencher por reflexão o ID, que normalmente é gerado pelo banco
    private SolicitacaoCredito criarSolicitacao(Long id) {
        SolicitacaoCredito solicitacao = new SolicitacaoCredito(
                new BigDecimal("3000"), new BigDecimal("6000"), 5);
        ReflectionTestUtils.setField(solicitacao, "id", id);
        return solicitacao;
    }

    // Criar um resultado com o ID informado; usar null para simular um resultado ainda não salvo
    private ResultadoAnalise criarResultado(Long id, StatusDecisao status, SolicitacaoCredito solicitacao) {
        ResultadoAnalise resultado = new ResultadoAnalise(status, "Justificativa " + status, solicitacao);
        ReflectionTestUtils.setField(resultado, "id", id);
        return resultado;
    }
}
