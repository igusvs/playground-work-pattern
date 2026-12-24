package org.example.patterns.singleton.antes;

/**
 * CÓDIGO "ANTES": o Singleton "de tutorial", que muita gente escreve em entrevista.
 *
 * Leia e tente identificar:
 *  1. O que acontece se duas threads chamarem getInstance() ao mesmo tempo, com instancia == null?
 *  2. O "contador++" é uma operação só ou três (ler, somar, gravar)?
 *  3. Como escrever um teste que espera "PED-000001" se outro teste já gerou números antes?
 *  4. O construtor é privado. Isso impede MESMO alguém de criar outra instância? (pense em reflection)
 *
 * NÃO altere esta classe. Rode DemoProblemasSingleton para ver os problemas acontecendo.
 */
public class GeradorNumeroPedidoLegado {

    private static GeradorNumeroPedidoLegado instancia;

    private int contador;

    private GeradorNumeroPedidoLegado() {
        // simula uma inicialização "pesada" (ler o último número do banco, por exemplo)
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static GeradorNumeroPedidoLegado getInstance() {
        if (instancia == null) {                       // ⚠️ duas threads podem passar aqui juntas
            instancia = new GeradorNumeroPedidoLegado();
        }
        return instancia;
    }

    public String proximo() {
        contador++;                                    // ⚠️ não é atômico
        return "PED-%06d".formatted(contador);
    }
}
