package org.example.patterns.singleton;

/**
 * Contrato para quem gera números de pedido.
 *
 * Quem PRECISA de um número (o ServicoPedido) depende desta interface, e não do Singleton.
 * Assim, em produção usamos GeradorNumeroPedido.getInstance(), e em teste uma lambda.
 */
@FunctionalInterface
public interface GeradorNumero {

    String proximo();
}
