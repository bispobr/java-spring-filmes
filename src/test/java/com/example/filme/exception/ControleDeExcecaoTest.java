package com.example.filme.exception;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class ControleDeExcecaoTest {

    @Test
    void naoDeveExporMensagemInternaDaExcecao() {
        String detalheInterno = "database-host-interno: senha=nao-expor";
        ResponseEntity<Map<String, String>> resposta =
                new ControleDeExcecao().handleOutrasExceptions(new IllegalStateException(detalheInterno));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertEquals("Erro interno inesperado", resposta.getBody().get("error"));
        assertNotNull(resposta.getBody().get("correlationId"));
        assertFalse(resposta.getBody().toString().contains(detalheInterno));
    }
}
