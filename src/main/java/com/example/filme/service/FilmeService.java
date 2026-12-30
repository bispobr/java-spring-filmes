package com.example.filme.service;

import com.example.filme.SocrataProperties;
import com.example.filme.dto.BuscaRequisicaoDTO;
import com.example.filme.model.Filme;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Slf4j
@Service
public class FilmeService {

    private final WebClient webClient;
    private final SocrataProperties properties;

    public FilmeService(WebClient.Builder builder, SocrataProperties properties) {
        this.properties = Objects.requireNonNull(properties, "SocrataProperties é obrigatório");
        validarConfiguracao(properties);
        this.webClient = builder.baseUrl(properties.getBaseUrl()).build();
    }

    @Cacheable(value = "dados")
    public List<Filme> pegarTodosFilmes() {
        List<Filme> filmes = new ArrayList<>();

        for (int page = 0; page < properties.getMaxPages(); page++) {
            int offset = page * properties.getPageSize();
            List<Filme> registros = carregarPagina(offset);
            filmes.addAll(registros);

            if (registros.size() < properties.getPageSize()) {
                log.info("Consulta Socrata concluída. Registros carregados: {}", filmes.size());
                return filmes;
            }
        }

        throw new IllegalStateException(
                "A consulta Socrata excedeu o limite configurado de páginas; nenhum resultado parcial será retornado.");
    }

    private List<Filme> carregarPagina(int offset) {
        Mono<List<Filme>> requisicao = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("$limit", properties.getPageSize())
                        .queryParam("$offset", offset)
                        .build())
                .retrieve()
                .bodyToFlux(Filme.class)
                .collectList()
                .timeout(properties.getTimeout());

        if (properties.getMaxAttempts() > 1) {
            requisicao = requisicao.retryWhen(Retry.backoff(
                            properties.getMaxAttempts() - 1, Duration.ofMillis(250))
                    .maxBackoff(Duration.ofSeconds(2))
                    .filter(this::falhaTransitoria));
        }

        Duration limiteTotal = properties.getTimeout()
                .multipliedBy(properties.getMaxAttempts())
                .plusSeconds(properties.getMaxAttempts());
        List<Filme> registros = requisicao.block(limiteTotal);
        return registros == null ? List.of() : registros;
    }

    private boolean falhaTransitoria(Throwable erro) {
        return erro instanceof WebClientRequestException
                || erro instanceof TimeoutException
                || (erro instanceof WebClientResponseException resposta
                    && (resposta.getStatusCode().is5xxServerError()
                        || resposta.getStatusCode().value() == 429));
    }

    private void validarConfiguracao(SocrataProperties configuracao) {
        if (configuracao.getBaseUrl() == null || configuracao.getBaseUrl().isBlank()) {
            throw new IllegalArgumentException("A URL base da API Socrata deve ser informada.");
        }
        if (configuracao.getTimeout() == null || configuracao.getTimeout().isZero()
                || configuracao.getTimeout().isNegative()) {
            throw new IllegalArgumentException("O timeout da API Socrata deve ser positivo.");
        }
        if (configuracao.getPageSize() < 1 || configuracao.getPageSize() > 50_000) {
            throw new IllegalArgumentException("O tamanho da página Socrata deve estar entre 1 e 50000.");
        }
        if (configuracao.getMaxPages() < 1 || configuracao.getMaxAttempts() < 1
                || configuracao.getMaxAttempts() > 5) {
            throw new IllegalArgumentException("Os limites de páginas e tentativas da API Socrata são inválidos.");
        }
    }

    public List<Filme> filtrarPorTitulo(BuscaRequisicaoDTO busca) {
        log.info("Filtro por título");
        return pegarTodosFilmes().stream()
                .filter(filme -> filme.getTitle() != null
                        && filme.getTitle().toLowerCase().contains(busca.busca().toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<String> buscarPorPrefixo(BuscaRequisicaoDTO prefixo) {
        log.info("Filtro por prefixo");
        return pegarTodosFilmes().stream()
                .map(Filme::getTitle)
                .filter(Objects::nonNull)
                .filter(titulo -> titulo.toLowerCase().startsWith(prefixo.busca().toLowerCase()))
                .distinct()
                .sorted()
                .limit(10)
                .collect(Collectors.toList());
    }

    public List<Filme> filtrarPorDiretor(BuscaRequisicaoDTO busca) {
        log.info("Filtro por diretor");
        return pegarTodosFilmes().stream()
                .filter(filme -> filme.getDirector() != null
                        && filme.getDirector().toLowerCase().contains(busca.busca().toLowerCase()))
                .collect(Collectors.toList());
    }
}
