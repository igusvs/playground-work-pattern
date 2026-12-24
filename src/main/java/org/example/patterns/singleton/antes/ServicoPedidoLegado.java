package org.example.patterns.singleton.antes;

/**
 * CÓDIGO "ANTES": o serviço busca o Singleton por conta própria.
 *
 * Repare: olhando só a assinatura (construtor e métodos públicos), não dá para saber
 * que esta classe depende de um gerador de números. A dependência está ESCONDIDA no meio do método.
 * Em teste, não há como trocar o gerador por um falso: você fica preso ao estado global.
 */
public class ServicoPedidoLegado {

    public String registrar(String cliente) {
        String numero = GeradorNumeroPedidoLegado.getInstance().proximo();
        return numero + " registrado para " + cliente;
    }
}
