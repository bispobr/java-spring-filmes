package com.example.filme.service;

import com.example.filme.SocrataProperties;
import com.example.filme.model.Filme;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static org.junit.jupiter.api.Assertions.*;

class FilmeServiceIntegrationTest {

    private MockWebServer servidor;

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = new MockWebServer();
        servidor.start();
    }

    @AfterEach
    void encerrarServidor() throws IOException {
        servidor.shutdown();
    }

    @Test
    void deveConsultarTodasAsPaginasDaApiExterna() throws InterruptedException {
        servidor.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("[{\"title\":\"Filme A\"},{\"title\":\"Filme B\"}]"));
        servidor.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("[{\"title\":\"Filme C\"}]"));

        FilmeService service = new FilmeService(WebClient.builder(), propriedades(2, 3));

        List<Filme> filmes = service.pegarTodosFilmes();

        assertEquals(3, filmes.size());
        assertEquals("Filme A", filmes.getFirst().getTitle());
        RecordedRequest primeira = servidor.takeRequest(1, TimeUnit.SECONDS);
        RecordedRequest segunda = servidor.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(primeira);
        assertNotNull(segunda);
        assertEquals("2", primeira.getRequestUrl().queryParameter("$limit"));
        assertEquals("0", primeira.getRequestUrl().queryParameter("$offset"));
        assertEquals("2", segunda.getRequestUrl().queryParameter("$offset"));
    }

    @Test
    void deveRepetirUmaFalhaTransitóriaLimitada() {
        servidor.enqueue(new MockResponse().setResponseCode(503));
        servidor.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("[{\"title\":\"Filme A\"}]"));

        FilmeService service = new FilmeService(WebClient.builder(), propriedades(10, 2));

        List<Filme> filmes = service.pegarTodosFilmes();

        assertEquals(1, filmes.size());
        assertEquals(2, servidor.getRequestCount());
    }

    @Test
    void deveRespeitarOTempoLimiteDaConsulta() {
        servidor.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("[{\"title\":\"Filme A\"}]")
                .setBodyDelay(500, TimeUnit.MILLISECONDS));

        SocrataProperties propriedades = propriedades(10, 1);
        propriedades.setTimeout(Duration.ofMillis(100));
        propriedades.setMaxAttempts(1);
        FilmeService service = new FilmeService(WebClient.builder(), propriedades);

        assertThrows(RuntimeException.class, service::pegarTodosFilmes);
    }

    @Test
    void deveFalharSemRetornarDadosParciaisQuandoAtingirOLimiteDePaginas() {
        servidor.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("[{\"title\":\"Filme A\"}]"));

        FilmeService service = new FilmeService(WebClient.builder(), propriedades(1, 1));

        assertThrows(IllegalStateException.class, service::pegarTodosFilmes);
    }

    private SocrataProperties propriedades(int tamanhoPagina, int maximoPaginas) {
        SocrataProperties propriedades = new SocrataProperties();
        propriedades.setBaseUrl(servidor.url("/resource/yitu-d5am.json").toString());
        propriedades.setPageSize(tamanhoPagina);
        propriedades.setMaxPages(maximoPaginas);
        propriedades.setMaxAttempts(2);
        propriedades.setTimeout(Duration.ofSeconds(2));
        return propriedades;
    }
}
