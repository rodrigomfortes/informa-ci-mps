# ADR-0010: Strategy para os critérios de busca de publicações

- **Status:** aceito
- **Data:** 2026-12-08
- **Requisitos relacionados:** RF17, RF12, NF-MAN-01; Projeto Final

## Contexto

O Projeto Final pede três padrões ainda não usados, ligados ao documento de requisitos. O UC18 (Buscar publicações) estava a especificar. A busca tem critérios diferentes (palavra-chave, categoria, autor), cada um com a sua regra de comparação, e é provável que surjam outros (por período, por local). Fazer um método de busca para cada critério, ou um único método com um `switch`, obrigaria a mexer no gerenciador e na fachada a cada critério novo.

## Decisão

1. **Estratégia:** a interface `EstrategiaDeBusca`, no pacote `controle`, com `atende(Publicacao)` e `getDescricao()`.
2. **Estratégias concretas:** `BuscaPorPalavraChave` (título ou texto, sem diferenciar maiúsculas, minúsculas e acentos), `BuscaPorCategoria` e `BuscaPorAutor` (login completo, sem diferenciar maiúsculas). Cada uma valida o seu valor na construção; um valor em branco é recusado.
3. **Contexto:** `GerenciadorDePublicacoes.buscar(EstrategiaDeBusca)` percorre o feed e mantém as publicações que a estratégia aceita, na ordem do feed. Ele não sabe qual critério está usando.
4. **Quem escolhe:** a tela de publicações pergunta o critério e cria a estratégia correspondente; a fachada (`buscarPublicacoes`) só a repassa, pelo `BuscarPublicacoesComando` (ADR-0007).
5. **Registro:** a busca avisa os observadores (ADR-0008) como `BUSCA_DE_PUBLICACOES`, que conta como acesso (RF12) e, por ser consulta, fica fora da auditoria (RF15).

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Um método por critério na fachada e no gerenciador | Cada critério novo exigiria mudar as duas classes e a tela |
| Um método com o tipo de critério e um `switch` | As regras de comparação ficariam juntas num só lugar, que cresceria a cada critério |
| Usar `Predicate<Publicacao>` direto | Funcionaria, mas a tela não teria como descrever o critério usado, e as regras de validação de cada um ficariam soltas |

## Consequências

- **Positivas:** um critério novo é uma classe nova e uma opção na tela, sem mudar o gerenciador, a fachada nem os outros critérios. Cada regra de comparação é testada sozinha.
- **Negativas / riscos:** mais quatro tipos para uma busca hoje simples. A busca percorre o feed inteiro, o que basta para o volume do Informa CI, mas não para milhares de publicações. Ainda não há como combinar critérios.
