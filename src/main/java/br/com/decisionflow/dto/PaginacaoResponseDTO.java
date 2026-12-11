package br.com.decisionflow.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Define a resposta paginada da API sem expor diretamente a estrutura de Page do Spring.
 *
 * @param <T> tipo dos itens retornados em content
 * @param content itens da página consultada
 * @param pagina número da página, começando em zero
 * @param tamanho capacidade da página, que pode ser maior que a quantidade de itens retornados
 * @param totalElementos total de registros da consulta em todas as páginas
 * @param totalPaginas quantidade total de páginas da consulta
 * @param primeira indica se a página consultada é a primeira
 * @param ultima indica se não há uma próxima página
 */
public record PaginacaoResponseDTO<T>(
        List<T> content,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean primeira,
        boolean ultima) {

    // Copiar o conteúdo e os metadados preservados na conversão dos resultados para DTOs
    public PaginacaoResponseDTO(Page<T> page) {
        this(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
