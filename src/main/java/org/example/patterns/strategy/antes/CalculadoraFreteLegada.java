package org.example.patterns.strategy.antes;

import org.example.patterns.strategy.Pedido;

import java.math.BigDecimal;

/**
 * CÓDIGO "ANTES" — funciona, mas tem problemas de design.
 *
 * Leia e tente identificar:
 *  1. O que acontece quando o time de negócio pedir um novo tipo de frete?
 *  2. Quantos motivos diferentes essa classe tem para mudar? (SRP)
 *  3. Dá para adicionar um frete novo sem editar esta classe? (OCP)
 *  4. Repare na regra "FRETE_GRATIS": ela duplica a regra do PAC.
 *  5. E se alguém passar "sedex" em minúsculo ou "SEDEXX"?
 *
 * NÃO altere esta classe. Ela serve de referência para o comportamento esperado.
 */
public class CalculadoraFreteLegada {

    public BigDecimal calcularFrete(Pedido pedido, String tipo) {
        if (tipo.equals("PAC")) {
            // R$ 10,00 fixo + R$ 2,00 por kg
            return new BigDecimal("10.00")
                    .add(pedido.pesoKg().multiply(new BigDecimal("2.00")));
        } else if (tipo.equals("SEDEX")) {
            // R$ 20,00 fixo + R$ 4,00 por kg
            return new BigDecimal("20.00")
                    .add(pedido.pesoKg().multiply(new BigDecimal("4.00")));
        } else if (tipo.equals("RETIRADA")) {
            // retirada na loja não tem custo
            return BigDecimal.ZERO;
        } else if (tipo.equals("FRETE_GRATIS")) {
            // grátis para pedidos a partir de R$ 200,00; abaixo disso cobra PAC
            if (pedido.valorProdutos().compareTo(new BigDecimal("200.00")) >= 0) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal("10.00")
                    .add(pedido.pesoKg().multiply(new BigDecimal("2.00")));
        } else {
            throw new IllegalArgumentException("Tipo de frete desconhecido: " + tipo);
        }
    }

    public BigDecimal calcularTotal(Pedido pedido, String tipoFrete) {
        return pedido.valorProdutos().add(calcularFrete(pedido, tipoFrete));
    }
}
