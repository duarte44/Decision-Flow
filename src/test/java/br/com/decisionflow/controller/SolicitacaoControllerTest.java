package br.com.decisionflow.controller;

import br.com.decisionflow.dominio.StatusDecisao;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.exception.SolicitacaoNaoEncontradaException;
import br.com.decisionflow.service.SolicitacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Carregar apenas a camada web: controller, validação e tratamento global de exceções, sem banco de dados
@WebMvcTest(SolicitacaoController.class)
class SolicitacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Substituir o serviço por um mock para testar somente o comportamento HTTP
    @MockitoBean
    private SolicitacaoService solicitacaoService;

    // Rejeitar a renda zero na validação do DTO, antes de chamar o serviço
    @Test
    void PostComRendaZero() throws Exception {
        // Arrange
        String json = """
        {
            "rendaMensal": 0,
            "valorSolicitado": 6000,
            "prazoMeses": 12
        }
        """;

        // Act
        var resposta = mockMvc.perform(post("/solicitacoes").content(json).contentType(MediaType.APPLICATION_JSON));

        // Assert
        resposta.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.rendaMensal").value("A renda mensal deve ser maior que zero"));

        verifyNoInteractions(solicitacaoService);
    }

    // Devolver em JSON o resultado fornecido pelo serviço e o endereço da solicitação criada
    @Test
    void postValido() throws Exception {
        // Arrange
        String json = """
        {
            "rendaMensal": 3000,
            "valorSolicitado": 6000,
            "prazoMeses": 12
        }
        """;

        when(solicitacaoService.processarSolicitacao(any()))
                .thenReturn(new ResultadoResponseDTO(1L, 1L, StatusDecisao.APROVADA, "Solicitação aprovada"));

        // Act
        var resposta = mockMvc.perform(post("/solicitacoes").content(json).contentType(MediaType.APPLICATION_JSON));

        // Assert
        resposta.andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/solicitacoes/1"))
                .andExpect(jsonPath("$.status").value("APROVADA"))
                .andExpect(jsonPath("$.idSolicitacao").value(1));
    }

    // Converter a exceção de solicitação não encontrada em HTTP 404
    @Test
    void getIdInexistente() throws Exception {
        // Arrange
        when(solicitacaoService.buscarPorId(99L))
                .thenThrow(new SolicitacaoNaoEncontradaException("Solicitação não encontrada"));

        // Act
        var resposta = mockMvc.perform(get("/solicitacoes/99"));

        // Assert
        resposta.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Solicitação não encontrada"));
    }

    // Responder com HTTP 400 quando o ID não pode ser convertido para Long
    @Test
    void getIdInvalido() throws Exception {
        // Arrange
        String idInvalido = "abc";

        // Act
        var resposta = mockMvc.perform(get("/solicitacoes/{id}", idInvalido));

        // Assert
        resposta.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'id': abc"));
    }

    // Validar o filtro de renda mínima recebido na URL
    @Test
    void rendaNegativa() throws Exception {
        // Arrange
        String rendaMinima = "-1";

        // Act
        var resposta = mockMvc.perform(get("/solicitacoes").param("rendaMinima", rendaMinima));

        // Assert
        resposta.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.rendaMinima").value("A renda mínima não pode ser negativa"));
    }

    // Responder sem conteúdo após a exclusão; o método do serviço é void e dispensa when(...)
    @Test
    void deveRetornar204AoExcluirSolicitacao() throws Exception {
        // Arrange
        Long id = 1L;

        // Act
        var resposta = mockMvc.perform(delete("/solicitacoes/{id}", id));

        // Assert
        resposta.andExpect(status().isNoContent());

        // Confirmar que o controller encaminhou o ID ao serviço
        verify(solicitacaoService).excluirSolicitacao(id);
    }

    // Rejeitar um corpo com valor incompatível com o tipo do campo (texto em rendaMensal)
    @Test
    void deveRetornar400QuandoJsonForInvalido() throws Exception {
        // Arrange
        String json = """
       {
       "rendaMensal": "abc",
       "valorSolicitado": 6000,
       "prazoMeses": 12}
       """;

        // Act
        var resposta = mockMvc.perform(post("/solicitacoes").content(json).contentType(MediaType.APPLICATION_JSON));

        // Assert
        resposta.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição inválido ou mal formatado."));

        verifyNoInteractions(solicitacaoService);
    }

    // Preservar o HTTP 404 do Spring para rotas inexistentes, sem convertê-lo em erro 500
    @Test
    void deveRetornar404QuandoRotaNaoExiste() throws Exception {
        // Arrange
        String rotaInexistente = "/rota-inexistente";

        // Act
        var resposta = mockMvc.perform(get(rotaInexistente));

        // Assert
        resposta.andExpect(status().isNotFound());
    }

    // Responder com HTTP 500 e mensagem genérica, sem expor o detalhe interno da exceção
    @Test
    void deveRetornar500QuandoOcorrerErroInesperado() throws Exception {
        // Arrange
        Long id = 1L;

        when(solicitacaoService.buscarPorId(1L)).thenThrow(new RuntimeException("detalhe interno"));

        // Act
        var resposta = mockMvc.perform(get("/solicitacoes/{id}", id));

        // Assert
        resposta.andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor."));
    }
}
