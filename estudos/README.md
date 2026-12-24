# Estudo de Design Patterns

Domínio usado nos exercícios: **e-commerce** (pedidos, frete, pagamento, notificações).

## Como funciona cada exercício
1. Leia o guia (`estudos/NN-pattern.md`) e o código "antes" no pacote `antes`.
2. Rode o teste do pattern em `src/test/java/org/example/patterns/<pattern>`. Ele começa falhando.
3. Implemente os `TODO` até ficar verde.
4. Faça as partes 2 e 3 do guia e peça revisão ao Claude.

Rodar todos os testes no terminal (Maven do IntelliJ) ou pelo painel Maven › Lifecycle › test.

## Progresso

| # | Pattern | Categoria | Status |
|---|---|---|---|
| 1 | Strategy | Comportamental | 🟡 Parte 1 ok; faltam Partes 2 e 3 |
| 2 | Factory Method | Criacional | ⬜ |
| 3 | Builder | Criacional | ⬜ |
| 4 | Singleton (e por que evitar) | Criacional | 🟡 em andamento |
| 5 | Adapter | Estrutural | ⬜ |
| 6 | Decorator | Estrutural | ⬜ |
| 7 | Facade | Estrutural | ⬜ |
| 8 | Proxy | Estrutural | ⬜ |
| 9 | Observer | Comportamental | ⬜ |
| 10 | Template Method | Comportamental | ⬜ |
| 11 | Chain of Responsibility | Comportamental | ⬜ |
| 12 | Command | Comportamental | ⬜ |
| 13 | State | Comportamental | ⬜ |
| 14 | Repository, DTO, DI | Arquitetura | ⬜ |
| 15 | Projeto final: sistema de pedidos | Integração | ⬜ |

> Começamos pelo Strategy (e não por Singleton) porque ele é o mais útil no dia a dia,
> ensina o princípio mais importante (programar para interfaces) e prepara o terreno para os outros.
