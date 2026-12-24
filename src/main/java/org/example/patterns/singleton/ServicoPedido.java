package org.example.patterns.singleton;

import org.example.patterns.singleton.antes.GeradorNumeroPedidoLegado;

/**
 * A versão corrigida do ServicoPedidoLegado.
 *
 * Em vez de chamar GeradorNumeroPedido.getInstance() lá dentro (dependência escondida),
 * o serviço RECEBE o gerador pelo construtor. Isso é Injeção de Dependência (DI).
 *
 * Quem monta o objeto decide qual gerador usar:
 *   produção: new ServicoPedido(GeradorNumeroPedido.getInstance())
 *   teste:    new ServicoPedido(() -> "PED-TESTE")
 */
public class ServicoPedido {

    /**
     * TODO 4: guardar o gerador. Não aceite null (falhe aqui, logo na criação,
     * e não lá na frente com um NullPointerException misterioso).
     */
    public ServicoPedido(GeradorNumero gerador) {
        if (gerador == null)
            throw new NullPointerException();
    }

    /**
     * TODO 5: registrar o pedido usando o número do gerador recebido.
     */
    public PedidoRegistrado registrar(String cliente) {
        String numero = GeradorNumeroPedidoLegado.getInstance().proximo();

        return new PedidoRegistrado(numero, cliente);
    }
}
