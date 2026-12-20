package org.example.patterns.strategy;

import java.math.BigDecimal;

/**
 * TODO: frete grátis quando o valor dos produtos for >= valorMinimo.
 * Abaixo disso, delega o cálculo para a estratégia "senao".
 *
 * Repare: no código legado a regra do PAC estava DUPLICADA aqui.
 * Com Strategy, essa classe reaproveita QUALQUER outra estratégia
 * (PAC, SEDEX...) sem conhecer os detalhes dela.
 */
public class FreteGratisAcimaDe implements EstrategiaFrete {

    BigDecimal valorIntancia;
    EstrategiaFrete estrategiaFrete;

    public FreteGratisAcimaDe(BigDecimal valorMinimo, EstrategiaFrete senao) {
        this.valorIntancia = valorMinimo;
        this.estrategiaFrete = senao;
    }

    @Override
    public BigDecimal calcular(Pedido pedido) {

        if (this.valorIntancia.compareTo(pedido.valorProdutos()) <= 0)
            return  BigDecimal.ZERO;
        else
            return estrategiaFrete.calcular(pedido);

    }
}
