## ADDED Requirements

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
