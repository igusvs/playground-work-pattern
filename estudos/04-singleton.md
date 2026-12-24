# 04 — Singleton (e por que evitar)

> **Intenção (GoF):** garantir que uma classe tenha **uma única instância** e oferecer
> um **ponto de acesso global** a ela.

O Singleton é o pattern mais perguntado em entrevista. Ele também é o mais criticado.
Neste exercício você aprende a escrevê-lo **do jeito certo** e a explicar **por que quase sempre
é melhor não usá-lo diretamente**. Saber as duas coisas é o que diferencia um júnior de um pleno.

## O problema

Abra o pacote `src/main/java/org/example/patterns/singleton/antes`.

- `GeradorNumeroPedidoLegado`: o Singleton "de tutorial" (`if (instancia == null) instancia = new ...`).
- `ServicoPedidoLegado`: um serviço que chama `GeradorNumeroPedidoLegado.getInstance()` lá dentro.
- `DemoProblemasSingleton`: **rode este `main`** e veja os bugs acontecendo.

Problemas:

- **Não é thread-safe (criação):** duas threads podem ver `instancia == null` ao mesmo tempo e criar duas instâncias.
- **Não é thread-safe (estado):** `contador++` é ler + somar + gravar. Duas threads podem gerar o mesmo número de pedido.
- **Construtor privado não é blindagem:** com reflection (`setAccessible(true)`) qualquer um cria outra instância.
- **Estado global:** o número gerado depende do que **outros** códigos (e outros testes!) fizeram antes.
- **Dependência escondida:** a assinatura do `ServicoPedidoLegado` não mostra que ele precisa de um gerador.
  Em teste, não dá para trocá-lo por um falso.

## As formas de implementar (decore isto para entrevista)

| Forma | Lazy? | Thread-safe? | Observação |
|---|---|---|---|
| Ingênua (`if null → new`) | ✅ | ❌ | É o código "antes". Nunca use. |
| Eager (`static final INSTANCIA = new ...`) | ❌ | ✅ | Simples. A JVM garante a inicialização da classe uma vez só. |
| `synchronized` no `getInstance()` | ✅ | ✅ | Correto, mas paga o custo do lock em **toda** chamada. |
| Double-checked locking | ✅ | ✅* | *Só com o campo `volatile`. Sem ele, outra thread pode ver um objeto construído pela metade. |
| Holder (Bill Pugh) | ✅ | ✅ | Classe interna estática: ela só é carregada no primeiro uso. Sem lock nenhum. |
| `enum` com um valor | ❌ | ✅ | Recomendado por Joshua Bloch (*Effective Java*, item 3). Resiste a reflection e serialização. |

Exemplo da forma eager, para você ter uma referência:

```java
public final class Relogio {
    private static final Relogio INSTANCIA = new Relogio();
    private Relogio() { }
    public static Relogio getInstance() { return INSTANCIA; }
}
```

## A solução do exercício: duas ideias juntas

```
     ┌────────────────┐   depende de   ┌────────────────────┐
     │ ServicoPedido  │ ─────────────▶ │ «interface»        │
     │ (recebe pelo   │                │ GeradorNumero      │
     │  construtor)   │                │ + proximo()        │
     └────────────────┘                └─────────▲──────────┘
                                   ┌─────────────┴─────────────┐
                        ┌──────────┴──────────┐      ┌─────────┴─────────┐
                        │ GeradorNumeroPedido │      │ lambda em teste   │
                        │ (Singleton: produção)│      │ () -> "PED-TESTE" │
                        └─────────────────────┘      └───────────────────┘
```

1. **Singleton bem feito:** `GeradorNumeroPedido` é lazy, thread-safe e não repete números.
2. **Ninguém chama `getInstance()` no meio da regra de negócio.** O `ServicoPedido` recebe um
   `GeradorNumero` pelo construtor (injeção de dependência). Só quem **monta** os objetos sabe
   que, em produção, o gerador é o Singleton.

> Esta é a ideia principal do exercício: o problema não é **existir uma instância só**. O problema é
> o **acesso global** (`Classe.getInstance()` espalhado pelo código). É exatamente isso que o Spring faz:
> todo `@Service` é uma instância única (escopo *singleton*), mas ninguém chama `getInstance()`.
> O container injeta.

## Exercício

### Parte 1: implementar (os testes guiam)
1. Rode `DemoProblemasSingleton` e leia a saída. Rode 2 ou 3 vezes e compare os números.
2. Rode `src/test/java/org/example/patterns/singleton/SingletonTest.java`. Tudo vai falhar.
3. Implemente os `TODO` em `GeradorNumeroPedido` (use o **holder idiom**) e em `ServicoPedido`.
4. Rode de novo até ficar tudo verde ✅.

Leia o comentário no teste `numerosSaoSequenciais`. Ele mostra, na prática, por que testar código com Singleton é chato.

### Parte 2: quebrando e blindando (você escreve os testes)
1. **Enum Singleton:** crie `enum ConfiguracaoLoja` com um único valor `INSTANCIA`, guardando a moeda (`"BRL"`)
   e o valor mínimo para frete grátis (`200.00`). Escreva um teste para ele.
2. **Ataque por reflection:** escreva um teste que tenta criar uma segunda instância de `GeradorNumeroPedido`
   via reflection (como o `problema3Reflection` da demo). O que acontece? Tente o mesmo com o `enum`. Qual a diferença?
   Como você poderia blindar o `GeradorNumeroPedido` contra isso?
3. **Ataque por serialização:** faça um experimento (pode ser em um teste ou num `main` descartável) com uma classe
   Singleton que implementa `Serializable`. Serialize, desserialize e compare com `==`. O que acontece?
   Pesquise o método `readResolve()`. E o `enum`, tem esse problema?

### Parte 3: reflexão (responda por escrito aqui embaixo)
- Por que muita gente considera o Singleton um **anti-pattern**? Cite pelo menos 3 motivos.
- Qual a diferença entre o Singleton do GoF e um bean com escopo *singleton* no Spring?
- Quando você usaria um Singleton "de verdade" (com `getInstance()`), sem container de DI?
- Singleton vs. classe utilitária só com métodos `static` (como `Math`): quando usar cada um?

## Onde você já viu Singleton

- `Runtime.getRuntime()`: uma JVM, um `Runtime`.
- `java.awt.Desktop.getDesktop()`.
- `Collections.emptyList()`: devolve sempre a mesma lista vazia imutável. É uma forma "leve" de Singleton.
- **Spring:** escopo padrão dos beans (`@Service`, `@Component`, `@Repository`) é *singleton*, mas **por container**, e não por JVM.
- Loggers (`LoggerFactory.getLogger(...)`) e pools de conexão costumam ter uma instância compartilhada.

## Quando NÃO usar (quase sempre)

- Para "facilitar o acesso" a um objeto: isso é uma variável global com outro nome.
- Quando o objeto guarda estado que muda e que testes diferentes vão enxergar.
- Quando você tem um container de DI (Spring, Quarkus, Micronaut): deixe o container controlar o ciclo de vida.
- Quando talvez você precise de duas instâncias um dia (multi-tenant, uma por loja, etc.).

## Perguntas de entrevista

1. Como implementar um Singleton thread-safe? Cite mais de uma forma e compare.
2. Por que o double-checked locking precisa de `volatile`?
3. Como "quebrar" um Singleton? (reflection, serialização, `clone()`, class loaders diferentes) Como se proteger?
4. Por que o `enum` é considerado a melhor implementação?
5. Singleton é um anti-pattern? Por quê?
6. O bean do Spring é um Singleton? Ele é thread-safe?

---

## Minhas respostas da Parte 3

_(escreva aqui)_
