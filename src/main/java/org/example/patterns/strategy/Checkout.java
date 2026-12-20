package org.example.patterns.strategy;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * CONTEXTO do Strategy: quem USA a estratégia.
 *
 * O Checkout não sabe (e não deve saber) se o frete é PAC, SEDEX ou outro.
 * Ele recebe uma EstrategiaFrete e delega o cálculo para ela.
 */
public class Checkout {

    /**
     * TODO: total = valor dos produtos + frete calculado pela estratégia.
     * Regra extra: a estratégia não pode ser null
     * (lance IllegalArgumentException ou NullPointerException).
     */
    public BigDecimal calcularTotal(Pedido pedido, EstrategiaFrete estrategia) {
        if(Objects.nonNull(estrategia)){
            return pedido.valorProdutos().add(estrategia.calcular(pedido));
        }

        throw new UnsupportedOperationException("TODO: implementar Checkout");
    }
}
