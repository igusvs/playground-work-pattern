package org.example.patterns.singleton;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rode esta classe no IntelliJ. No começo tudo falha. Seu objetivo: deixar tudo verde.
 */
class SingletonTest {

    private static final String FORMATO = "PED-\\d{6}";

    private static long numeroDe(String pedido) {
        return Long.parseLong(pedido.substring("PED-".length()));
    }

    @Nested
    @DisplayName("GeradorNumeroPedido (o Singleton)")
    class GeradorNumeroPedidoTest {

        @Test
        void sempreDevolveAMesmaInstancia() {
            assertSame(GeradorNumeroPedido.getInstance(), GeradorNumeroPedido.getInstance());
        }

        @Test
        void construtorEhPrivado() {
            Constructor<?>[] construtores = GeradorNumeroPedido.class.getDeclaredConstructors();
            assertEquals(1, construtores.length);
            assertTrue(Modifier.isPrivate(construtores[0].getModifiers()),
                    "se o construtor não for privado, qualquer um faz new GeradorNumeroPedido()");
        }

        @Test
        void numeroTemFormatoPedComSeisDigitos() {
            String numero = GeradorNumeroPedido.getInstance().proximo();
            assertTrue(numero.matches(FORMATO), () -> "formato inválido: " + numero);
        }

        /*
         * Repare: NÃO dá para escrever assertEquals("PED-000001", ...).
         * O Singleton guarda estado global, e outros testes já geraram números antes deste.
         * O resultado depende da ORDEM em que os testes rodam. Esse é um dos motivos
         * pelos quais o Singleton é considerado um problema para testes.
         */
        @Test
        void numerosSaoSequenciais() {
            var gerador = GeradorNumeroPedido.getInstance();
            long primeiro = numeroDe(gerador.proximo());
            long segundo = numeroDe(gerador.proximo());
            assertEquals(primeiro + 1, segundo);
        }

        @Test
        void mesmaInstanciaComVariasThreadsAoMesmoTempo() throws Exception {
            int threads = 32;
            CountDownLatch largada = new CountDownLatch(1);
            List<Future<GeradorNumeroPedido>> resultados = new ArrayList<>();

            try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
                for (int i = 0; i < threads; i++) {
                    resultados.add(pool.submit(() -> {
                        largada.await();
                        return GeradorNumeroPedido.getInstance();
                    }));
                }
                largada.countDown();

                GeradorNumeroPedido primeira = resultados.getFirst().get();
                for (Future<GeradorNumeroPedido> resultado : resultados) {
                    assertSame(primeira, resultado.get());
                }
            }
        }

        @Test
        void numerosNuncaSeRepetemComVariasThreads() throws Exception {
            int threads = 16;
            int chamadasPorThread = 5_000;
            Set<String> numeros = ConcurrentHashMap.newKeySet();
            CountDownLatch largada = new CountDownLatch(1);
            var gerador = GeradorNumeroPedido.getInstance();

            try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
                List<Future<?>> tarefas = new ArrayList<>();
                for (int i = 0; i < threads; i++) {
                    tarefas.add(pool.submit(() -> {
                        largada.await();
                        for (int j = 0; j < chamadasPorThread; j++) {
                            numeros.add(gerador.proximo());
                        }
                        return null;
                    }));
                }
                largada.countDown();
                for (Future<?> tarefa : tarefas) {
                    tarefa.get(); // propaga exceções das threads para o teste
                }
            }

            assertEquals(threads * chamadasPorThread, numeros.size(),
                    "números repetidos: dois clientes receberiam o mesmo número de pedido");
        }
    }

    @Nested
    @DisplayName("ServicoPedido (dependência injetada, e não buscada)")
    class ServicoPedidoTest {

        @Test
        void usaOGeradorRecebidoNoConstrutor() {
            var servico = new ServicoPedido(() -> "PED-TESTE");

            var registrado = servico.registrar("Ana");

            assertEquals("PED-TESTE", registrado.numero());
            assertEquals("Ana", registrado.cliente());
        }

        @Test
        void comGeradorFalsoOTesteEhPrevisivel() {
            // Aqui SIM dá para afirmar o número exato: o estado é deste teste, não global.
            var contador = new AtomicInteger();
            var servico = new ServicoPedido(() -> "PED-" + contador.incrementAndGet());

            assertEquals("PED-1", servico.registrar("Ana").numero());
            assertEquals("PED-2", servico.registrar("Bia").numero());
        }

        @Test
        void naoAceitaGeradorNulo() {
            assertThrows(NullPointerException.class, () -> new ServicoPedido(null));
        }

        @Test
        void emProducaoUsaOSingleton() {
            var servico = new ServicoPedido(GeradorNumeroPedido.getInstance());

            String numero = servico.registrar("Caio").numero();

            assertTrue(numero.matches(FORMATO), () -> "formato inválido: " + numero);
        }
    }
}
