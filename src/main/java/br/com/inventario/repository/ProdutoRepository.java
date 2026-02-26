package br.com.inventario.repository;

import br.com.inventario.entity.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repositório de Produto com suporte a lock pessimista para operações de compra.
 *
 * PESSIMISTIC_WRITE (Lock de Banco):
 * - Ao chamar findByIdWithPessimisticWrite(id), o banco emite um SELECT ... FOR UPDATE.
 * - Nenhuma outra transação pode LER nem ESCREVER nessa linha até a transação atual COMMIT ou ROLLBACK.
 * - As requisições concorrentes ficam enfileiradas no banco: a segunda espera a primeira terminar.
 * - Assim garantimos que duas compras simultâneas do "último item" não leem a mesma quantidade
 *   e não vendem estoque negativo (overselling).
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Busca o produto pelo ID aplicando PESSIMISTIC_WRITE.
     * O lock é adquirido no momento da leitura e mantido até o fim da transação.
     *
     * @param id ID do produto
     * @return Optional com o produto travado, ou vazio se não existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produto p WHERE p.id = :id")
    Optional<Produto> findByIdWithPessimisticWrite(@Param("id") Long id);
}
