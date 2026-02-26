package br.com.inventario.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidade que representa um produto no inventário.
 * O campo 'quantidade' é o alvo do controle de concorrência:
 * múltiplas requisições de compra não podem resultar em estoque negativo (overselling).
 */
@Entity
@Table(name = "produto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal preco;

    /**
     * Quantidade em estoque. Decrementada em cada compra.
     * Protegida por PESSIMISTIC_WRITE no repositório para evitar race condition.
     */
    @Column(nullable = false)
    private Integer quantidade;
}
