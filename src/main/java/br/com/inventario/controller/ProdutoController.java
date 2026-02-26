package br.com.inventario.controller;

import br.com.inventario.entity.Produto;
import br.com.inventario.repository.ProdutoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API de produtos (CRUD). Útil para criar produtos e consultar estoque antes/depois dos testes de carga.
 */
@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
@Tag(name = "Produto", description = "CRUD de produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    @Operation(summary = "Listar todos os produtos")
    @GetMapping
    public List<Produto> listar() {
        return produtoRepository.findAll();
    }

    @Operation(summary = "Buscar produto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Criar produto")
    @PostMapping
    public ResponseEntity<Produto> criar(@RequestBody Produto produto) {
        Produto salvo = produtoRepository.save(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }
}
