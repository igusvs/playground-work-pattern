package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * STRATEGY: o contrato comum que todas as formas de calcular frete seguem.
 *
 * Cada implementação encapsula UM algoritmo de cálculo.
 * Quem usa (o Checkout) só conhece esta interface, nunca as classes concretas.
 */
public interface EstrategiaFrete {

    BigDecimal calcular(Pedido pedido);
}
