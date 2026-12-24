package org.example.patterns.singleton;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SINGLETON feito do jeito certo: lazy, thread-safe e sem synchronized em toda chamada.
 *
 * Requisitos (os testes verificam cada um):
 *  - existe UMA instância só, devolvida por getInstance();
 *  - ninguém de fora consegue dar "new" (o construtor deve ser privado);
 *  - getInstance() é seguro com várias threads chamando ao mesmo tempo;
 *  - proximo() devolve "PED-000001", "PED-000002"... sem NUNCA repetir, mesmo com várias threads.
 *
 * Dica: pesquise "Initialization-on-demand holder idiom" (ou "Bill Pugh Singleton")
 * e java.util.concurrent.atomic.AtomicLong.
 */
public final class GeradorNumeroPedido implements GeradorNumero {

    private static GeradorNumeroPedido INSTANCE;
    private static final String prefix = "PED-";
    private static AtomicInteger contador = new AtomicInteger(0);
    /**
     * TODO 1: este construtor não deveria ser público.
     */
    private GeradorNumeroPedido() {
        System.out.println("Inicializando construtor");


    }

    /**
     * TODO 2: devolver sempre a mesma instância, criada só na primeira chamada,
     * de forma thread-safe.
     */
    public static GeradorNumeroPedido getInstance() {

        GeradorNumeroPedido geradorNumeroPedido = INSTANCE;

        if(INSTANCE != null)
            return INSTANCE;

        synchronized (GeradorNumero.class){
            if(INSTANCE == null){
                INSTANCE = new GeradorNumeroPedido();
            }
        }

        return INSTANCE;
    }

    /**
     * TODO 3: próximo número no formato PED-000001 (6 dígitos, com zeros à esquerda).
     * Não pode repetir número com várias threads chamando ao mesmo tempo.
     */
    @Override
    public String proximo() {
        contador.incrementAndGet();
        return prefix.concat("%06d".formatted(contador.get()));

    }
}
