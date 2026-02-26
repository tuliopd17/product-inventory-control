package br.com.inventario.config;

import br.com.inventario.entity.Produto;
import br.com.inventario.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Cria um produto de exemplo com quantidade 2 para facilitar testes de concorrência.
 * Ativo apenas quando spring.profiles.active não inclui "test".
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProdutoRepository produtoRepository;

    @Override
    public void run(String... args) {
        if (produtoRepository.count() == 0) {
            Produto p = produtoRepository.save(Produto.builder()
                    .nome("Produto Teste Concorrência")
                    .preco(new BigDecimal("99.90"))
                    .quantidade(2)
                    .build());
            log.info("Produto de teste criado: id={}, quantidade={}", p.getId(), p.getQuantidade());
        }
    }
}
