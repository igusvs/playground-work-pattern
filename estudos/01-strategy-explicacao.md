# Entendendo o Strategy de verdade

> Este arquivo explica o **conceito**. Os exemplos usam **descontos** de propósito, e não frete,
> para não entregar a resposta do seu exercício. Depois de entender aqui, aplique no frete.

---

## 1. A ideia em uma frase

**Separe o "O QUE fazer" do "COMO fazer", e deixe o "COMO" ser trocável.**

O código principal sabe *o que* precisa acontecer ("calcule o desconto").
Ele delega o *como* ("10% para clientes VIP", "R$ 20 de cupom"...) para um objeto separado, a **estratégia**.

---

## 2. Uma analogia do mundo real

Você vai do trabalho para casa usando o **Google Maps**. O objetivo é sempre o mesmo: **chegar em casa**.
O jeito de chegar muda:

- 🚗 de carro
- 🚌 de ônibus
- 🚲 de bicicleta
- 🚶 a pé

O app não tem uma função enorme com `if (carro) {...} else if (ônibus) {...}` misturando todas as lógicas.
Cada modo é um **algoritmo de rota** separado. Você **escolhe** um, e o app só pede "me dá a rota".

| Na analogia | No Strategy |
|---|---|
| "Me dá uma rota" | a **interface** (contrato) |
| carro, ônibus, bike, a pé | as **estratégias concretas** |
| o app do Maps | o **contexto** (quem usa) |
| você escolhendo o modo | o **cliente** que decide qual estratégia passar |

---

## 3. O problema, em código

Uma loja precisa calcular descontos:

```java
public class CalculadoraDesconto {

    public BigDecimal calcular(BigDecimal valor, String tipoCliente) {
        if (tipoCliente.equals("COMUM")) {
            return BigDecimal.ZERO;
        } else if (tipoCliente.equals("VIP")) {
            return valor.multiply(new BigDecimal("0.10"));
        } else if (tipoCliente.equals("FUNCIONARIO")) {
            return valor.multiply(new BigDecimal("0.30"));
        } else if (tipoCliente.equals("BLACK_FRIDAY")) {
            return valor.multiply(new BigDecimal("0.50"));
        }
        throw new IllegalArgumentException("Tipo inválido: " + tipoCliente);
    }
}
```

Parece inofensivo. Agora imagine **um ano depois**:

- O marketing cria 12 campanhas novas. São 12 `else if` a mais.
- O desconto VIP passa a depender do histórico de compras. O bloco VIP ganha 40 linhas e acesso ao banco.
- Dois devs mexem na mesma classe ao mesmo tempo. Conflito de merge.
- Alguém altera o Black Friday e **quebra o VIP sem querer**.

O problema de fundo é que **coisas que mudam por motivos diferentes estão no mesmo lugar.**

---

## 4. A solução, passo a passo

### Passo 1: identifique o que VARIA

Aqui, o que varia é **a regra de cálculo do desconto**. O resto (receber um valor, devolver um desconto) é sempre igual.

> 💡 Princípio de design: *"Encapsule o que varia."*

### Passo 2: crie um contrato (interface) para o que varia

```java
public interface EstrategiaDesconto {
    BigDecimal calcular(BigDecimal valor);
}
```

Esse é o "me dá uma rota" da analogia. Ele não diz **como**, só **o que** toda regra deve saber fazer.

### Passo 3: cada variação vira uma classe

```java
public class SemDesconto implements EstrategiaDesconto {
    public BigDecimal calcular(BigDecimal valor) {
        return BigDecimal.ZERO;
    }
}

public class DescontoPercentual implements EstrategiaDesconto {
    private final BigDecimal percentual;

    public DescontoPercentual(String percentual) {
        this.percentual = new BigDecimal(percentual);
    }

    public BigDecimal calcular(BigDecimal valor) {
        return valor.multiply(percentual);
    }
}
```

Repare que `DescontoPercentual` recebe o percentual no construtor. Uma única classe serve para VIP (10%),
funcionário (30%) e Black Friday (50%). **Estratégias podem ter configuração.**

### Passo 4: o contexto recebe a estratégia, em vez de decidir

```java
public class Caixa {

    public BigDecimal totalAPagar(BigDecimal valor, EstrategiaDesconto estrategia) {
        return valor.subtract(estrategia.calcular(valor));
    }
}
```

O `Caixa` **não tem nenhum `if`**. Ele não sabe se é VIP ou Black Friday, e nem quer saber.

### Passo 5: quem chama escolhe

```java
Caixa caixa = new Caixa();

caixa.totalAPagar(new BigDecimal("100"), new SemDesconto());              // 100
caixa.totalAPagar(new BigDecimal("100"), new DescontoPercentual("0.10")); // 90
caixa.totalAPagar(new BigDecimal("100"), new DescontoPercentual("0.50")); // 50
```

---

## 5. O que acontece em tempo de execução

```
 Cliente                    Caixa                      EstrategiaDesconto
   │                          │                         (DescontoPercentual 10%)
   │ totalAPagar(100, vip) ──▶│                                  │
   │                          │ ── calcular(100) ──────────────▶ │
   │                          │                                  │ 100 × 0.10
   │                          │ ◀────────────────────────── 10 ──│
   │                          │ 100 − 10                         │
   │ ◀──────────────── 90 ────│                                  │
```

O `Caixa` chama `estrategia.calcular(...)` sem saber qual classe está do outro lado.
Isso é **polimorfismo**: a JVM decide em tempo de execução qual implementação roda.
**O Strategy é, no fundo, polimorfismo usado de forma intencional.**

---

## 6. Por que isso é melhor (com nomes que caem em entrevista)

| Benefício | Princípio | Na prática |
|---|---|---|
| Regra nova = classe nova, sem editar as antigas | **OCP**: aberto para extensão, fechado para modificação | Criar `DescontoAniversario` não arrisca quebrar o VIP |
| Cada classe tem uma responsabilidade | **SRP** | O bug do Black Friday fica isolado no Black Friday |
| O contexto depende da interface, não das classes | **DIP**: inversão de dependência | O `Caixa` não importa nenhuma classe concreta |
| Testes pequenos e focados | Testabilidade | Testar `DescontoPercentual` não exige montar o `Caixa` |
| Trocar o algoritmo em tempo de execução | Flexibilidade | A regra pode vir de config, banco ou feature flag |

---

## 7. Truques avançados (usados no mercado)

### 7.1 Estratégia como lambda

Se a interface tem **um único método**, ela é uma *interface funcional*:

```java
EstrategiaDesconto cupom20Reais = valor -> new BigDecimal("20");
caixa.totalAPagar(new BigDecimal("100"), cupom20Reais); // 80
```

Para regras simples, nem precisa criar classe. Aliás, o `Comparator` do Java **é** um Strategy:

```java
produtos.sort(Comparator.comparing(Produto::preco));   // estratégia: por preço
produtos.sort(Comparator.comparing(Produto::nome));    // estratégia: por nome
```

O `sort` (contexto) é o mesmo. Muda só a estratégia de comparação.

### 7.2 Estratégia que usa outra estratégia (composição)

```java
public class DescontoComTeto implements EstrategiaDesconto {
    private final EstrategiaDesconto base;
    private final BigDecimal teto;

    public DescontoComTeto(EstrategiaDesconto base, String teto) {
        this.base = base;
        this.teto = new BigDecimal(teto);
    }

    public BigDecimal calcular(BigDecimal valor) {
        return base.calcular(valor).min(teto);  // aplica a base, mas limita ao teto
    }
}

// 50% de desconto, mas no máximo R$ 100
new DescontoComTeto(new DescontoPercentual("0.50"), "100");
```

Uma estratégia "embrulha" outra e reaproveita a lógica dela sem copiar código.
👀 **Isso tem tudo a ver com uma das classes do seu exercício.**

### 7.3 Escolher a estratégia sem `if`: um mapa

Em algum lugar alguém precisa transformar `"VIP"` (vindo de uma API, por exemplo) na estratégia certa.
Em vez de `if/else`:

```java
Map<String, EstrategiaDesconto> estrategias = Map.of(
        "COMUM", new SemDesconto(),
        "VIP", new DescontoPercentual("0.10"),
        "FUNCIONARIO", new DescontoPercentual("0.30")
);

EstrategiaDesconto escolhida = estrategias.get(tipoCliente);
```

### 7.4 No Spring Boot (o mais comum em empresa)

```java
public interface EstrategiaDesconto {
    String tipo();                       // "VIP", "COMUM"...
    BigDecimal calcular(BigDecimal valor);
}

@Component
class DescontoVip implements EstrategiaDesconto { ... }

@Component
class SemDesconto implements EstrategiaDesconto { ... }

@Service
class CaixaService {
    private final Map<String, EstrategiaDesconto> porTipo;

    // O Spring injeta TODAS as implementações automaticamente
    CaixaService(List<EstrategiaDesconto> estrategias) {
        this.porTipo = estrategias.stream()
                .collect(Collectors.toMap(EstrategiaDesconto::tipo, e -> e));
    }
}
```

Para criar uma regra nova, basta criar uma classe com `@Component`. **Nenhuma outra linha muda.**

---

## 8. Erros comuns de iniciante

❌ **Colocar o `if` dentro do contexto mesmo assim**
```java
if (estrategia instanceof DescontoPercentual) { ... }  // anulou o pattern
```

❌ **Estratégias que conhecem o contexto ou umas às outras sem necessidade.** Cada uma deve ser autossuficiente.

❌ **Usar Strategy para tudo.** Duas regras que nunca mudam? Um `if` resolve e é mais legível.

❌ **Interface "gorda"**, com 8 métodos que nem toda estratégia usa. Mantenha o contrato mínimo.

---

## 9. Strategy x outros patterns parecidos

| Pattern | Semelhança | Diferença |
|---|---|---|
| **State** | Estrutura idêntica (interface + implementações + contexto) | No State o **próprio objeto troca** de estado sozinho. No Strategy **quem chama escolhe** |
| **Template Method** | Também varia partes de um algoritmo | Usa **herança** (sobrescreve métodos). Strategy usa **composição** (passa um objeto) |
| **Decorator** | Também "embrulha" objetos (veja 7.2) | Decorator **adiciona comportamento** mantendo a mesma interface. Strategy **substitui** o algoritmo |
| **Factory** | Costumam andar juntos | Factory **cria/escolhe** a estratégia. Strategy **executa** o algoritmo |

---

## 10. Resumo para colar na parede

```
1. Ache o que VARIA.
2. Crie uma INTERFACE para isso.
3. Cada variação vira uma CLASSE (ou lambda).
4. O CONTEXTO recebe a interface e delega. Nada de if.
5. Quem CHAMA decide qual estratégia usar.
```

> **Pergunta de entrevista:** "O que é Strategy?"
> **Resposta curta:** "É um pattern comportamental que encapsula algoritmos intercambiáveis
> atrás de uma interface comum. O código cliente depende só da interface, então dá para
> adicionar ou trocar comportamentos sem modificar o código existente (Open/Closed).
> Um exemplo no JDK é o `Comparator`. No Spring, costumo injetar uma lista de implementações
> e montar um mapa por tipo."

---

✅ **Agora volte ao exercício** (`01-strategy.md`) e tente mapear:
qual é a interface, quais são as estratégias concretas, quem é o contexto e qual classe faz o truque da seção 7.2.
