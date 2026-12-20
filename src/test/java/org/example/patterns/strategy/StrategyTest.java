package org.example.patterns.strategy;

import org.example.patterns.strategy.antes.CalculadoraFreteLegada;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Rode esta classe no IntelliJ (botão verde ao lado do nome da classe).
 * No começo tudo falha com "TODO". Seu objetivo: deixar tudo verde.
 */
class StrategyTest {

    /** Compara valores monetários ignorando escala (15 == 15.00). */
    private static void assertValor(String esperado, BigDecimal atual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(atual),
                () -> "esperado R$ " + esperado + " mas foi R$ " + atual);
    }

    @Nested
    @DisplayName("Estratégias de frete")
    class Estrategias {

        @Test
        void pacCobraDezMaisDoisPorKg() {
            assertValor("15.00", new FretePac().calcular(Pedido.de("50.00", "2.5")));
        }

        @Test
        void sedexCobraVinteMaisQuatroPorKg() {
            assertValor("30.00", new FreteSedex().calcular(Pedido.de("50.00", "2.5")));
        }

        @Test
        void retiradaNaLojaEhGratis() {
            assertValor("0", new RetiradaNaLoja().calcular(Pedido.de("50.00", "10")));
        }

        @Test
        void freteGratisQuandoAtingeValorMinimo() {
            var estrategia = new FreteGratisAcimaDe(new BigDecimal("200.00"), new FretePac());
            assertValor("0", estrategia.calcular(Pedido.de("200.00", "3")));
        }

        @Test
        void freteGratisDelegaParaOutraEstrategiaAbaixoDoMinimo() {
            var comPac = new FreteGratisAcimaDe(new BigDecimal("200.00"), new FretePac());
            var comSedex = new FreteGratisAcimaDe(new BigDecimal("200.00"), new FreteSedex());

            assertValor("16.00", comPac.calcular(Pedido.de("199.99", "3")));
            assertValor("32.00", comSedex.calcular(Pedido.de("199.99", "3")));
        }
    }

    @Nested
    @DisplayName("Checkout (contexto)")
    class CheckoutTest {

        private final Checkout checkout = new Checkout();

        @Test
        void somaProdutosComFreteDaEstrategia() {
            var pedido = Pedido.de("100.00", "1");
            assertValor("112.00", checkout.calcularTotal(pedido, new FretePac()));
            assertValor("124.00", checkout.calcularTotal(pedido, new FreteSedex()));
            assertValor("100.00", checkout.calcularTotal(pedido, new RetiradaNaLoja()));
        }

        @Test
        void aceitaQualquerEstrategiaInclusiveLambda() {
            // Como EstrategiaFrete tem um único método, ela é uma interface funcional.
            // Isso é Strategy "moderno" em Java: a estratégia pode ser uma lambda.
            EstrategiaFrete freteFixo = pedido -> new BigDecimal("7.90");
            assertValor("57.90", checkout.calcularTotal(Pedido.de("50.00", "1"), freteFixo));
        }

        @Test
        void naoAceitaEstrategiaNula() {
            assertThrows(RuntimeException.class,
                    () -> checkout.calcularTotal(Pedido.de("50.00", "1"), null));
        }
    }

    @Nested
    @DisplayName("Refatoração preserva o comportamento do legado")
    class ComparacaoComLegado {

        private final CalculadoraFreteLegada legado = new CalculadoraFreteLegada();
        private final Checkout checkout = new Checkout();

        @ParameterizedTest(name = "{0}: produtos R$ {1}, {2} kg")
        @CsvSource({
                "PAC,          50.00,  2.5",
                "SEDEX,        50.00,  2.5",
                "RETIRADA,     80.00,  4",
                "FRETE_GRATIS, 150.00, 1.2",
                "FRETE_GRATIS, 250.00, 1.2",
        })
        void mesmoResultadoQueOLegado(String tipo, String valor, String peso) {
            var pedido = Pedido.de(valor, peso);
            EstrategiaFrete estrategia = switch (tipo) {
                case "PAC" -> new FretePac();
                case "SEDEX" -> new FreteSedex();
                case "RETIRADA" -> new RetiradaNaLoja();
                case "FRETE_GRATIS" -> new FreteGratisAcimaDe(new BigDecimal("200.00"), new FretePac());
                default -> throw new IllegalArgumentException(tipo);
            };

            assertEquals(0,
                    legado.calcularTotal(pedido, tipo).compareTo(checkout.calcularTotal(pedido, estrategia)));
        }
    }
}
