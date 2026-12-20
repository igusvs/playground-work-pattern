# 01 — Strategy

> **Intenção (GoF):** definir uma família de algoritmos, encapsular cada um deles e torná-los
> intercambiáveis. O Strategy permite que o algoritmo varie independentemente de quem o usa.

## O problema

Abra `src/main/java/org/example/patterns/strategy/antes/CalculadoraFreteLegada.java`.

É o código clássico de empresa: um `if/else` (ou `switch`) que cresce a cada regra nova.
Problemas:

- **Viola o OCP (Open/Closed):** todo frete novo obriga a editar a mesma classe. Mais risco de quebrar o que já funciona.
- **Viola o SRP:** uma classe conhece TODAS as regras de frete.
- **Duplicação:** a regra do PAC aparece duas vezes.
- **Difícil de testar:** para testar SEDEX você passa pelo código de todos os outros.
- **Tipagem fraca:** `"SEDEXX"` compila sem reclamar.

## A solução

```
           ┌──────────────┐        usa         ┌────────────────────┐
           │   Checkout   │ ─────────────────▶ │ «interface»        │
           │  (contexto)  │                    │ EstrategiaFrete    │
           └──────────────┘                    │ + calcular(pedido) │
                                               └─────────▲──────────┘
                     ┌──────────────┬──────────────┬─────┴───────────────┐
                ┌────┴────┐   ┌─────┴─────┐  ┌─────┴────────┐  ┌─────────┴──────────┐
                │FretePac │   │FreteSedex │  │RetiradaNaLoja│  │FreteGratisAcimaDe  │
                └─────────┘   └───────────┘  └──────────────┘  │ (delega p/ outra)  │
                                                               └────────────────────┘
```

Três papéis:

| Papel | No exercício |
|---|---|
| **Strategy** (contrato) | `EstrategiaFrete` |
| **ConcreteStrategy** (algoritmos) | `FretePac`, `FreteSedex`, `RetiradaNaLoja`, `FreteGratisAcimaDe` |
| **Context** (quem usa) | `Checkout` |

## Exercício

### Parte 1: implementar (os testes guiam)
1. Abra `src/test/java/org/example/patterns/strategy/StrategyTest.java` e rode-o no IntelliJ. Tudo vai falhar.
2. Implemente os `TODO` em `FretePac`, `FreteSedex`, `RetiradaNaLoja`, `FreteGratisAcimaDe` e `Checkout`.
3. Rode de novo até ficar tudo verde ✅.

Dica: o `Checkout` deve ficar com **uma linha** de lógica. Se ele tiver `if` para tipo de frete, algo está errado.

### Parte 2: sinta o benefício (sem testes prontos, você escreve)
1. **Frete expresso por drone:** R$ 35,00 fixo, mas só aceita pedidos de até 5 kg (acima disso lança exceção).
   Crie a classe e um teste para ela, **sem modificar nenhuma classe existente**. Esse é o OCP na prática.
2. **Escolha por tipo:** em produção o tipo de frete chega como texto (ex.: JSON da API: `"tipoFrete": "SEDEX"`).
   Crie um `enum TipoFrete` e uma classe `SeletorFrete` que use um `Map<TipoFrete, EstrategiaFrete>`
   para devolver a estratégia certa, **sem if/else nem switch**.
   (Spoiler: isso já é um passo em direção ao **Factory**, o próximo pattern.)

### Parte 3: reflexão (responda por escrito aqui embaixo)
- Strategy vs. simplesmente usar um `switch` com `enum`: quando o `switch` é suficiente?
- `FreteGratisAcimaDe` recebe outra estratégia no construtor. Que outro pattern isso lembra?

## Onde você já usou Strategy sem saber

- `Comparator` em `list.sort(Comparator.comparing(Pessoa::idade))`: cada `Comparator` é uma estratégia de ordenação.
- `java.util.concurrent.RejectedExecutionHandler` nos thread pools.
- **Spring:** injetar uma `List<EstrategiaFrete>` ou `Map<String, EstrategiaFrete>` com todos os beans que implementam a interface. É o jeito mais comum de aplicar Strategy em projetos Spring Boot.
- Lambdas: toda interface funcional (`Function`, `Predicate`...) é uma "estratégia leve".

## Quando NÃO usar

- Só existem 2 variações e elas nunca mudam: um `if` é mais simples.
- O algoritmo não varia em tempo de execução nem por configuração.
- Overengineering é um defeito real que aparece em code review.

## Perguntas de entrevista

1. O que é o Strategy e qual problema ele resolve?
2. Qual a diferença entre Strategy e State? (Estrutura quase igual. Muda a **intenção**: quem troca a estratégia e por quê.)
3. Qual a relação entre Strategy e o princípio Open/Closed?
4. Como você implementaria Strategy no Spring Boot?
5. Strategy vs. Template Method: composição vs. herança.

---

## Minhas respostas da Parte 3

_(escreva aqui)_
