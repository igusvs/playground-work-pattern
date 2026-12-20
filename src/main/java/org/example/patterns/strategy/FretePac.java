package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * TODO: R$ 10,00 fixo + R$ 2,00 por kg.
 */
public class FretePac implements EstrategiaFrete {

    final static BigDecimal valorFixo = new BigDecimal(10);
    final static BigDecimal precoKilo = new BigDecimal(2);

    @Override
    public BigDecimal calcular(Pedido pedido) {
        BigDecimal valorPorKilo = precoKilo.multiply(pedido.pesoKg());
        return valorPorKilo.add(valorFixo);
    }
}
