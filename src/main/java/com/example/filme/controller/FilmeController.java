package com.example.filme.controller;

import com.example.filme.dto.BuscaRequisicaoDTO;
import com.example.filme.dto.BuscaRespostaDTO;
import com.example.filme.dto.FilmeRespostaDTO;
import com.example.filme.mapper.FilmeMapper;
import com.example.filme.model.Filme;
import com.example.filme.service.FilmeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/Filmes")
public class FilmeController {

    private final FilmeService filmeService;
    private final FilmeMapper mapper;

    public FilmeController(FilmeService filmeService, FilmeMapper mapper) {
        this.filmeService = filmeService;
        this.mapper = mapper;
    }

    @GetMapping("/TodosFilmes")
    @Operation(description = "Endpoint responsável por listar Todos os filmes do acervo")
    @ApiResponse(responseCode = "200", description = "Listagem bem sucedida")
    @ApiResponse(responseCode = "500", description = "Erro interno")
    public ResponseEntity<List<FilmeRespostaDTO>> listarFilmes() {
        log.info("Requisição para listar todos os filmes recebida");
        return ResponseEntity.ok(mapper.paraRespostaList(filmeService.pegarTodosFilmes()));
    }

    @PostMapping("/titulo")
    @Operation(description = "Endpoint responsável por listar filmes por titulo e seus dados presente no acervo")
    @ApiResponse(responseCode = "200", description = "Listagem bem sucedida")
    @ApiResponse(responseCode = "400", description = "Erro de Requisição")
    @ApiResponse(responseCode = "404", description = "Não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno")
    public ResponseEntity<Object> listarFilmesPorTitulo(@RequestBody @Valid BuscaRequisicaoDTO dto) {
        log.info("Requisição para listar filmes por título recebida");
        List<Filme> encontrados = filmeService.filtrarPorTitulo(dto);
        if (encontrados.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapper.paraRespostaList(encontrados));
    }

    @PostMapping("/buscaprefixo")
    @Operation(description = "Endpoint responsável por listar titulos de filmes do acervo baseado em um prefixo")
    @ApiResponse(responseCode = "200", description = "Listagem bem sucedida")
    @ApiResponse(responseCode = "400", description = "Erro de Requisição")
    @ApiResponse(responseCode = "404", description = "Não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno")
    public ResponseEntity<List<BuscaRespostaDTO>> buscarPrefixo(@RequestBody @Valid BuscaRequisicaoDTO prefixo) {
        log.info("Requisição de busca por título recebida");
        List<String> encontrados = filmeService.buscarPorPrefixo(prefixo);
        if (encontrados.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapper.paraRespostaBuscaList(encontrados));
    }

    @PostMapping("/diretor")
    @Operation(description = "Endpoint responsável por listar filmes feitos pelo diretor")
    @ApiResponse(responseCode = "200", description = "Listagem bem sucedida")
    @ApiResponse(responseCode = "400", description = "Erro de Requisição")
    @ApiResponse(responseCode = "404", description = "Não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno")
    public ResponseEntity<List<FilmeRespostaDTO>> listarFilmesPorDiretor(
            @RequestBody @Valid BuscaRequisicaoDTO diretor) {
        log.info("Requisição de listagem por diretor recebida");
        List<Filme> encontrados = filmeService.filtrarPorDiretor(diretor);
        if (encontrados.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapper.paraRespostaList(encontrados));
    }
}
