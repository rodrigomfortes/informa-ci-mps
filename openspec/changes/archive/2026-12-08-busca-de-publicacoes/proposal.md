# Proposta: buscar publicações (Projeto Final)

## Por quê

O Projeto Final pede mais três padrões de projeto, ligados ao documento de requisitos. A Visão (§2.3) prevê a busca no Módulo de Notícias, e o UC18 (Buscar publicações) ainda estava "a especificar". Com o feed crescendo, rolar a lista inteira para achar uma palestra ou um comunicado da coordenação deixa de ser prático.

## O que muda

- **RF17 — Buscar publicações** (UC18): a opção "6 - Buscar publicações" da tela de publicações busca por palavra-chave, categoria ou autor e mostra o resultado na ordem do feed.
- **Padrão Strategy:** cada critério é uma `EstrategiaDeBusca` (`BuscaPorPalavraChave`, `BuscaPorCategoria`, `BuscaPorAutor`); o `GerenciadorDePublicacoes` filtra o feed com a estratégia recebida, sem saber qual é.

## Fora do escopo

- Combinar critérios numa mesma busca.
- Buscar por período (data do evento ou da publicação).
- Buscar no mural de achados e perdidos (UC20 a UC22, ainda não implementados).

## Impacto

- Código: `controle` (`EstrategiaDeBusca` e os três critérios, `buscar` no `GerenciadorDePublicacoes`, `BuscarPublicacoesComando`, `buscarPublicacoes` na fachada), `entidade` (`TipoDeOperacao.BUSCA_DE_PUBLICACOES`, uma consulta), `fronteira` (opção 6 da tela de publicações).
- Arquitetura: [ADR-0010](../../../../docs/07-arquitetura/adr/0010-strategy-busca-de-publicacoes.md).
