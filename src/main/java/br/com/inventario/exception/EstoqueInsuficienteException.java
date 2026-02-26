package br.com.inventario.exception;

public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(Long produtoId, int quantidadeAtual) {
        super(String.format("Estoque insuficiente para produto id=%d. Quantidade atual: %d", produtoId, quantidadeAtual));
    }
}
