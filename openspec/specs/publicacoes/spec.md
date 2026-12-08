# publicacoes Specification

## Purpose
Módulo de Notícias do Informa CI: publicar, consultar o feed, editar, remover e buscar publicações (notícias, eventos, palestras e comunicados), e exibir a quantidade de entidades cadastradas. Núcleo essencial da Sprint 3; a busca veio no Projeto Final.

## Requirements

### Requirement: RF05 — Publicar
O sistema DEVE permitir que um usuário com papel Publicador crie uma publicação informando título, texto e categoria (Notícia, Evento, Palestra ou Comunicado), e, para Evento e Palestra, também data, horário e local. A publicação DEVE registrar o autor e a data de publicação. Uma publicação recusada NÃO DEVE ser armazenada.

**Prioridade:** Essencial
**Casos de uso:** UC14

#### Scenario: Palestra válida
- **GIVEN** o usuário "coordenacao@ci.ufpb.br" tem papel Publicador
- **WHEN** ele publica o título "Introdução a Rust", o texto "Palestra aberta a todos.", a categoria Palestra, a data "20/11/2026 14:00" e o local "Auditório do CI"
- **THEN** o sistema informa "Publicação criada: Introdução a Rust" e a publicação passa a aparecer no feed

#### Scenario: Autor sem papel Publicador
- **GIVEN** o usuário "ana@academico.ufpb.br" tem papel Membro
- **WHEN** ele tenta publicar
- **THEN** o sistema recusa informando "Publicação inválida: Apenas usuários com papel Publicador podem publicar."
- **AND** a quantidade de publicações não muda

#### Scenario: Autor não cadastrado
- **WHEN** o e-mail do autor informado é "ninguem@ci.ufpb.br", que não está cadastrado
- **THEN** o sistema recusa informando "Não foi possível publicar: Não existe usuário cadastrado com o e-mail ninguem@ci.ufpb.br."

#### Scenario: Evento sem data
- **WHEN** o Publicador escolhe a categoria Evento e deixa a data em branco
- **THEN** o sistema recusa informando "Publicação inválida: Publicações da categoria Evento exigem data e horário."

#### Scenario: Título vazio
- **WHEN** o Publicador deixa o título em branco
- **THEN** o sistema recusa informando "Publicação inválida: O título da publicação é obrigatório."

#### Scenario: Título longo
- **WHEN** o Publicador informa um título com 101 caracteres
- **THEN** o sistema recusa informando "Publicação inválida: O título deve ter no máximo 100 caracteres."

#### Scenario: Data em formato inválido
- **WHEN** o Publicador informa a data "31/02/2026 10:00"
- **THEN** o sistema informa "Data e horário inválidos: use o formato dd/mm/aaaa hh:mm, como 20/11/2026 14:00." e pede a data novamente

### Requirement: RF06 — Consultar o feed
O sistema DEVE listar as publicações da mais recente para a mais antiga, exibindo para cada uma o número na lista, a categoria, o título, o login do autor, a data de publicação, a data e o local (quando houver) e o texto.

**Prioridade:** Essencial
**Casos de uso:** UC15

#### Scenario: Feed com publicações
- **GIVEN** os comunicados "Primeira" e "Segunda" foram publicados nessa ordem
- **WHEN** o feed é solicitado
- **THEN** o sistema exibe "1. [Comunicado] Segunda" antes de "2. [Comunicado] Primeira"

#### Scenario: Feed vazio
- **GIVEN** não há publicações
- **WHEN** o feed é solicitado
- **THEN** o sistema exibe "Nenhuma publicação cadastrada."

### Requirement: RF07 — Editar publicação
O sistema DEVE permitir editar título, texto, categoria, data e local de uma publicação escolhida pelo número no feed, mantendo o autor, a data de publicação e a posição no feed. Campos deixados em branco DEVEM manter o valor atual, e "-" DEVE apagar a data ou o local. Uma edição recusada NÃO DEVE alterar a publicação.

**Prioridade:** Essencial
**Casos de uso:** UC16

#### Scenario: Edição de título
- **GIVEN** existe o comunicado "Mudança de sala"
- **WHEN** o Publicador o escolhe, informa o título "Mudança de sala da disciplina" e deixa os demais campos em branco
- **THEN** o sistema informa "Publicação editada: Mudança de sala da disciplina"
- **AND** o texto e a categoria continuam os mesmos

#### Scenario: Edição inválida
- **GIVEN** existe a palestra "Introdução a Rust"
- **WHEN** o Publicador apaga a data com "-"
- **THEN** o sistema recusa informando "Publicação inválida: Publicações da categoria Palestra exigem data e horário."
- **AND** a publicação continua com a data anterior

#### Scenario: Número inexistente
- **GIVEN** o feed tem 1 publicação
- **WHEN** o Publicador informa o número 7
- **THEN** o sistema exibe "Número inválido: 7" e nada é alterado

### Requirement: RF08 — Remover publicação
O sistema DEVE permitir remover uma publicação escolhida pelo número no feed, após confirmação.

**Prioridade:** Essencial
**Casos de uso:** UC17

#### Scenario: Remoção confirmada
- **GIVEN** existe o comunicado "Aviso antigo"
- **WHEN** o Publicador o escolhe e confirma com "s"
- **THEN** o sistema informa "Publicação removida: Aviso antigo" e a quantidade de publicações diminui em 1

#### Scenario: Remoção cancelada
- **WHEN** o Publicador escolhe uma publicação e responde "n"
- **THEN** o sistema informa "Remoção cancelada." e a quantidade de publicações não muda

### Requirement: RF09 — Quantidade de entidades cadastradas
O sistema DEVE exibir a quantidade total de entidades cadastradas, que é a soma de usuários e publicações, junto com a quantidade de cada uma.

**Prioridade:** Importante
**Casos de uso:** UC19

#### Scenario: Usuários e publicações cadastrados
- **GIVEN** há 1 usuário e 1 publicação cadastrados
- **WHEN** a quantidade de entidades é solicitada no menu principal
- **THEN** o sistema exibe "Entidades cadastradas: 2 (1 usuários, 1 publicações)"

#### Scenario: Nada cadastrado
- **GIVEN** não há usuários nem publicações
- **WHEN** a quantidade de entidades é solicitada
- **THEN** o sistema exibe "Entidades cadastradas: 0 (0 usuários, 0 publicações)"

### Requirement: RF14 — Desfazer a última edição de publicação
O sistema DEVE permitir desfazer a última edição de publicação concluída com sucesso, devolvendo a publicação editada por último ao título, texto, categoria, data e local de antes da edição, com o mesmo autor, a mesma data de publicação e a mesma posição no feed. Só a última edição DEVE poder ser desfeita, e uma única vez. Uma edição recusada NÃO DEVE substituir a última edição válida. Se a publicação editada for removida, NÃO DEVE haver edição para desfazer.

**Prioridade:** Importante
**Casos de uso:** UC25

#### Scenario: Desfazer a edição
- **GIVEN** o comunicado "Mudança de sala" foi editado para "Mudança de sala da disciplina"
- **WHEN** o Publicador escolhe "5 - Desfazer última edição"
- **THEN** o sistema informa "Edição desfeita: Mudança de sala" e o feed volta a mostrar o título "Mudança de sala"

#### Scenario: Só a última edição
- **GIVEN** um comunicado foi editado de "Versão 1" para "Versão 2" e depois para "Versão 3"
- **WHEN** o Publicador desfaz a última edição
- **THEN** o título volta a ser "Versão 2"
- **AND** um novo "desfazer" informa "Não há edição de publicação para desfazer."

#### Scenario: Nada para desfazer
- **GIVEN** nenhuma publicação foi editada desde que o sistema abriu
- **WHEN** o Publicador escolhe "5 - Desfazer última edição"
- **THEN** o sistema informa "Não há edição de publicação para desfazer." e nada é alterado

#### Scenario: Publicação removida
- **GIVEN** um comunicado foi editado e depois removido
- **WHEN** o Publicador escolhe "5 - Desfazer última edição"
- **THEN** o sistema informa "Não há edição de publicação para desfazer."

### Requirement: RF17 — Buscar publicações
O sistema DEVE permitir buscar publicações por um de três critérios: palavra-chave no título ou no texto (sem diferenciar maiúsculas, minúsculas e acentos), categoria ou login completo do autor (sem diferenciar maiúsculas e minúsculas). O resultado DEVE vir na ordem do feed (da mais recente para a mais antiga), com a quantidade encontrada e cada publicação exibida como no feed (RF06). Uma busca sem valor DEVE ser recusada. A busca DEVE contar como acesso (RF12), mas NÃO DEVE entrar na auditoria (RF15).

**Prioridade:** Importante
**Casos de uso:** UC18

#### Scenario: Busca por palavra-chave
- **GIVEN** existem os comunicados "Matrícula" e "Inscrição na maratona"
- **WHEN** o usuário escolhe "6 - Buscar publicações", o critério 1 (Palavra-chave) e informa "inscricao"
- **THEN** o sistema exibe "Publicações encontradas com palavra-chave "inscricao": 1" e a publicação "Inscrição na maratona"

#### Scenario: Busca por categoria
- **WHEN** o usuário escolhe o critério 2 (Categoria) e a categoria 4 (Comunicado)
- **THEN** o sistema exibe só as publicações da categoria Comunicado

#### Scenario: Busca por autor
- **GIVEN** o Publicador "coordenacao" tem 1 publicação
- **WHEN** o usuário escolhe o critério 3 (Autor) e informa "coordenacao"
- **THEN** o sistema exibe "Publicações encontradas com autor coordenacao: 1"

#### Scenario: Nada encontrado
- **WHEN** o usuário busca a palavra-chave "python" e nenhuma publicação a contém
- **THEN** o sistema exibe "Nenhuma publicação encontrada com palavra-chave "python"."

#### Scenario: Busca sem valor
- **WHEN** o usuário escolhe o critério 1 e deixa a palavra-chave em branco
- **THEN** o sistema recusa informando "Busca inválida: A palavra-chave da busca é obrigatória."
