package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * TODO: retirada na loja não tem custo.
 */
public class RetiradaNaLoja implements EstrategiaFrete {

    @Override
    public BigDecimal calcular(Pedido pedido) {
        return BigDecimal.ZERO;
    }
}
