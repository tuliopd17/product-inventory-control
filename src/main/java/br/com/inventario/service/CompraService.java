package br.com.inventario.service;

import br.com.inventario.entity.Produto;
import br.com.inventario.exception.EstoqueInsuficienteException;
import br.com.inventario.exception.ProdutoNaoEncontradoException;
import br.com.inventario.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de compra que utiliza o repositório com PESSIMISTIC_WRITE.
 * Toda a operação ocorre dentro de uma única transação, mantendo o lock na linha do produto.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CompraService {

    private static final int DELAY_MS = 2000;

    private final ProdutoRepository produtoRepository;

    /**
     * Executa a compra de 1 unidade do produto.
     * - Usa findByIdWithPessimisticWrite para adquirir lock na linha (SELECT ... FOR UPDATE).
     * - Simula processamento de 2 segundos (para testar concorrência).
     * - Decrementa a quantidade e persiste.
     * O lock só é liberado no commit da transação, evitando overselling.
     */
    @Transactional
    public Produto comprar(Long produtoId) {
        log.info("Iniciando compra do produto id={}", produtoId);

        Produto produto = produtoRepository.findByIdWithPessimisticWrite(produtoId)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(produtoId));

        if (produto.getQuantidade() < 1) {
            throw new EstoqueInsuficienteException(produtoId, produto.getQuantidade());
        }

        // Simula delay de 2 segundos para evidenciar o enfileiramento em testes de carga
        try {
            Thread.sleep(DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Compra interrompida", e);
        }

        produto.setQuantidade(produto.getQuantidade() - 1);
        produtoRepository.save(produto);

        log.info("Compra concluída. Produto id={} nova quantidade={}", produtoId, produto.getQuantidade());
        return produto;
    }
}
