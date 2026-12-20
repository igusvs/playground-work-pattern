package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * TODO: R$ 20,00 fixo + R$ 4,00 por kg.
 */
public class FreteSedex implements EstrategiaFrete {

    final static BigDecimal valorFixo = new BigDecimal(20);
    final static BigDecimal precoKilo = new BigDecimal(4);

    @Override
    public BigDecimal calcular(Pedido pedido) {
        BigDecimal valorPorKilo = precoKilo.multiply(pedido.pesoKg());
        return valorPorKilo.add(valorFixo);
    }
}
