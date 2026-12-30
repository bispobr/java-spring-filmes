package com.example.filme.controller;

import com.example.filme.dto.BuscaRequisicaoDTO;
import com.example.filme.dto.BuscaRespostaDTO;
import com.example.filme.dto.FilmeRespostaDTO;
import com.example.filme.exception.ControleDeExcecao;
import com.example.filme.mapper.FilmeMapper;
import com.example.filme.model.Filme;
import com.example.filme.service.FilmeService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FilmeControllerTest {

    private FilmeService filmeService;
    private FilmeMapper mapper;
    private FilmeController controller;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setup() {
        filmeService = mock(FilmeService.class);
        mapper = mock(FilmeMapper.class);
        controller = new FilmeController(filmeService, mapper);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ControleDeExcecao())
                .setValidator(validator)
                .build();
    }

    @Test
    void deveListarTodosOsFilmes() {
        Filme filme = new Filme("Titanic","1958","AVENIDA","FIC","tv","director","bell","bia","tia","123456","654872");
        FilmeRespostaDTO respostaDTO = new FilmeRespostaDTO("Titanic","1958","AVENIDA","FIC","tv","director","bell","bia","tia","123456","654872");
        when(filmeService.pegarTodosFilmes()).thenReturn(List.of(filme));
        when(mapper.paraRespostaList(List.of(filme))).thenReturn(List.of(respostaDTO));

        ResponseEntity<List<FilmeRespostaDTO>> resposta = controller.listarFilmes();

        assertEquals(200, resposta.getStatusCodeValue());
        assertEquals(1, resposta.getBody().size());
        assertEquals("Titanic", resposta.getBody().getFirst().title());
    }

    @Test
    void deveRetornarFilmesPorTitulo() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("Titanic");
        Filme filme = new Filme("Titanic","1958","AVENIDA","FIC","tv","director","bell","bia","tia","123456","654872");
        FilmeRespostaDTO respostaDTO = new FilmeRespostaDTO("Titanic","1958","AVENIDA","FIC","tv","director","bell","bia","tia","123456","654872");
        when(filmeService.filtrarPorTitulo(dto)).thenReturn(List.of(filme));
        when(mapper.paraRespostaList(List.of(filme))).thenReturn(List.of(respostaDTO));

        ResponseEntity<Object> resposta = controller.listarFilmesPorTitulo(dto);

        assertEquals(200, resposta.getStatusCodeValue());
        assertTrue(resposta.getBody() instanceof List);
    }

    @Test
    void deveRetornarNotFoundQuandoNenhumFilmeEncontradoPorTitulo() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("Inexistente");
        when(filmeService.filtrarPorTitulo(dto)).thenReturn(List.of());

        ResponseEntity<Object> resposta = controller.listarFilmesPorTitulo(dto);

        assertEquals(404, resposta.getStatusCodeValue());
    }

    @Test
    void deveBuscarTitulosPorPrefixo() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("Ti");
        List<String> titulos = List.of("Titanic");
        List<BuscaRespostaDTO> respostaDTO = List.of(new BuscaRespostaDTO("Titanic"));
        when(filmeService.buscarPorPrefixo(dto)).thenReturn(titulos);
        when(mapper.paraRespostaBuscaList(titulos)).thenReturn(respostaDTO);

        ResponseEntity<List<BuscaRespostaDTO>> resposta = controller.buscarPrefixo(dto);

        assertEquals(200, resposta.getStatusCodeValue());
        assertEquals(1, resposta.getBody().size());
        assertEquals("Titanic", resposta.getBody().getFirst().Resultado());
    }

    @Test
    void deveRetornarNotFoundSeNenhumPrefixoEncontrado() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("xyz");
        when(filmeService.buscarPorPrefixo(dto)).thenReturn(List.of());

        ResponseEntity<List<BuscaRespostaDTO>> resposta = controller.buscarPrefixo(dto);

        assertEquals(404, resposta.getStatusCodeValue());
    }

    @Test
    void deveListarFilmesPorDiretor() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("Cameron");
        Filme filme = new Filme("Titanic","1958","AVENIDA","FIC","tv","James Cameron","bell","bia","tia","123456","654872");
        FilmeRespostaDTO respostaDTO = new FilmeRespostaDTO("Titanic","1958","AVENIDA","FIC","tv","James Cameron","bell","bia","tia","123456","654872");
        when(filmeService.filtrarPorDiretor(dto)).thenReturn(List.of(filme));
        when(mapper.paraRespostaList(List.of(filme))).thenReturn(List.of(respostaDTO));

        ResponseEntity<List<FilmeRespostaDTO>> resposta = controller.listarFilmesPorDiretor(dto);

        assertEquals(200, resposta.getStatusCodeValue());
        assertEquals("Titanic", resposta.getBody().getFirst().title());
    }

    @Test
    void deveRetornarNotFoundSeDiretorNaoForEncontrado() {
        BuscaRequisicaoDTO dto = new BuscaRequisicaoDTO("Desconhecido");
        when(filmeService.filtrarPorDiretor(dto)).thenReturn(List.of());

        ResponseEntity<List<FilmeRespostaDTO>> resposta = controller.listarFilmesPorDiretor(dto);

        assertEquals(404, resposta.getStatusCodeValue());
    }

    @Test
    void deveRetornarBadRequestParaBuscaEmBranco() throws Exception {
        mockMvc.perform(post("/Filmes/titulo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"busca\":\" \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(filmeService);
    }

    @Test
    void deveRetornarBadRequestParaJsonMalformado() throws Exception {
        mockMvc.perform(post("/Filmes/titulo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(filmeService);
    }
}
