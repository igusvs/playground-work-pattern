package org.example.patterns.singleton.antes;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rode este main (botão verde ao lado de "main") e leia a saída.
 * Os números mudam a cada execução: é isso que torna esses bugs tão difíceis de achar em produção.
 *
 * Observação: rode-o em uma JVM nova. Depois que a instância existe, o problema 1 não se repete.
 */
public class DemoProblemasSingleton {

    public static void main(String[] args) throws Exception {
        problema1VariasInstancias();
        problema2NumerosRepetidos();
        problema3Reflection();
    }

    /** Várias threads chamam getInstance() ao mesmo tempo, logo na primeira vez. */
    private static void problema1VariasInstancias() throws InterruptedException {
        int threads = 20;
        Set<GeradorNumeroPedidoLegado> instancias = Collections.synchronizedSet(
                Collections.newSetFromMap(new IdentityHashMap<>()));
        CountDownLatch largada = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    largada.await();
                    instancias.add(GeradorNumeroPedidoLegado.getInstance());
                    return null;
                });
            }
            largada.countDown(); // todas as threads partem juntas
        }

        System.out.println("1) Instâncias criadas por 20 threads: " + instancias.size()
                + " (deveria ser 1)");
    }

    /** Várias threads pedem números ao mesmo tempo. */
    private static void problema2NumerosRepetidos() throws InterruptedException {
        int threads = 16;
        int chamadasPorThread = 10_000;
        Set<String> numeros = ConcurrentHashMap.newKeySet();
        AtomicInteger total = new AtomicInteger();
        GeradorNumeroPedidoLegado gerador = GeradorNumeroPedidoLegado.getInstance();

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    for (int j = 0; j < chamadasPorThread; j++) {
                        numeros.add(gerador.proximo());
                        total.incrementAndGet();
                    }
                });
            }
        }

        System.out.println("2) Números gerados: " + total.get()
                + " | distintos: " + numeros.size()
                + " | repetidos: " + (total.get() - numeros.size())
                + " (deveria ser 0 repetido: dois clientes com o mesmo número de pedido!)");
    }

    /** O construtor privado não impede nada. */
    private static void problema3Reflection() throws Exception {
        Constructor<GeradorNumeroPedidoLegado> construtor =
                GeradorNumeroPedidoLegado.class.getDeclaredConstructor();
        construtor.setAccessible(true);
        GeradorNumeroPedidoLegado clone = construtor.newInstance();

        System.out.println("3) Instância criada via reflection é a mesma? "
                + (clone == GeradorNumeroPedidoLegado.getInstance())
                + " | ela começa a contar do zero: " + clone.proximo());
    }
}
