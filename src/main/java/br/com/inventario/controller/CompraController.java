package br.com.inventario.controller;

import br.com.inventario.entity.Produto;
import br.com.inventario.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * API de compra. O endpoint POST /api/comprar/{id} decrementa 1 unidade do estoque
 * usando lock pessimista (PESSIMISTIC_WRITE) para evitar race condition e overselling.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Compra", description = "Operações de compra com controle de concorrência")
public class CompraController {

    private final CompraService compraService;

    @Operation(summary = "Comprar 1 unidade", description = "Decrementa 1 do estoque do produto. Usa lock pessimista no banco para evitar overselling.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compra realizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado"),
            @ApiResponse(responseCode = "409", description = "Estoque insuficiente")
    })
    @PostMapping("/comprar/{id}")
    public ResponseEntity<Produto> comprar(
            @Parameter(description = "ID do produto") @PathVariable Long id
    ) {
        Produto atualizado = compraService.comprar(id);
        return ResponseEntity.ok(atualizado);
    }
}
