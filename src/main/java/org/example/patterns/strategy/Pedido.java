package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * Dados do pedido usados no cálculo do frete.
 * Dinheiro e peso usam BigDecimal (no mercado, nunca use double para dinheiro).
 */
public record Pedido(BigDecimal valorProdutos, BigDecimal pesoKg) {

    public static Pedido de(String valorProdutos, String pesoKg) {
        return new Pedido(new BigDecimal(valorProdutos), new BigDecimal(pesoKg));
    }
}
