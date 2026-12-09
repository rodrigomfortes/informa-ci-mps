## ADDED Requirements

### Requirement: RF16 — Bloquear e desbloquear usuário
O sistema DEVE permitir que o Administrador bloqueie um usuário ativo ou desbloqueie um usuário bloqueado, escolhido pelo número na lista e após confirmação. Todo usuário DEVE começar ativo, e a listagem DEVE mostrar a situação de cada um ("Ativo" ou "Bloqueado"). Um usuário bloqueado continua cadastrado, mas NÃO DEVE poder publicar até ser desbloqueado; o que ele já publicou continua no feed. Editar um usuário NÃO DEVE mudar a sua situação. Bloqueio e desbloqueio DEVEM ser registrados na auditoria (RF15), e a situação DEVE ser preservada entre execuções.

**Prioridade:** Importante
**Casos de uso:** UC10

#### Scenario: Bloqueio confirmado
- **GIVEN** o usuário "anasouza" está ativo
- **WHEN** o Administrador escolhe a opção "5 - Bloquear ou desbloquear usuário", escolhe o usuário e confirma com "s"
- **THEN** o sistema informa "Usuário bloqueado: anasouza"
- **AND** a listagem exibe "anasouza | Ana Souza | ana@academico.ufpb.br | MEMBRO | Bloqueado"

#### Scenario: Desbloqueio confirmado
- **GIVEN** o usuário "anasouza" está bloqueado
- **WHEN** o Administrador o escolhe na mesma opção e confirma com "s"
- **THEN** o sistema informa "Usuário desbloqueado: anasouza" e ele volta a ficar ativo

#### Scenario: Operação cancelada
- **WHEN** o Administrador escolhe um usuário e responde "n"
- **THEN** o sistema informa "Operação cancelada." e a situação do usuário não muda

#### Scenario: Publicador bloqueado tenta publicar
- **GIVEN** o Publicador "coordenacao" está bloqueado
- **WHEN** alguém tenta publicar com o e-mail dele
- **THEN** o sistema recusa informando "Publicação inválida: O usuário coordenacao está bloqueado e não pode publicar."

#### Scenario: Bloqueio registrado na auditoria
- **WHEN** o usuário "anasouza" é bloqueado
- **THEN** a auditoria exibe uma linha com "Bloqueio de usuário - anasouza"
