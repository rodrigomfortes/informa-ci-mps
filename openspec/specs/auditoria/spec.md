# auditoria Specification

## Purpose
Registro das ações que alteram dados no Informa CI e consulta desse registro pelo Administrador (UC13). Feito com o padrão Observer no Projeto Final.

## Requirements

### Requirement: RF15 — Registrar e consultar a auditoria
O sistema DEVE registrar na auditoria cada operação concluída que altera dados: cadastro, edição e remoção de usuário; publicação, edição, remoção e desfazer edição de publicação. Cada registro DEVE guardar a data e a hora, a operação, o login do usuário envolvido e um detalhe (o papel do usuário ou o título da publicação). Consultas (listagem de usuários e feed) e operações recusadas NÃO DEVEM ser registradas, e uma falha ao guardar o registro NÃO DEVE impedir a operação. O e-mail NÃO DEVE ser guardado (NF-SEG-02). O Administrador DEVE poder consultar a auditoria pelo menu principal, da ação mais antiga para a mais recente.

**Prioridade:** Importante
**Casos de uso:** UC13

#### Scenario: Ação registrada
- **GIVEN** a auditoria está vazia
- **WHEN** o usuário Membro "anasouza" é cadastrado e a opção "5 - Auditoria" é escolhida
- **THEN** o sistema exibe "Ações registradas na auditoria: 1" e uma linha com "Cadastro de usuário - anasouza - Papel: MEMBRO"

#### Scenario: Consultas não entram na auditoria
- **WHEN** a lista de usuários e o feed são consultados
- **THEN** a auditoria continua vazia, mas os dois acessos continuam sendo registrados (RF12)

#### Scenario: Operação recusada
- **WHEN** alguém tenta publicar com o e-mail "ninguem@ci.ufpb.br", que não está cadastrado
- **THEN** nada é registrado na auditoria

#### Scenario: Auditoria vazia
- **GIVEN** nenhuma ação alterou dados
- **WHEN** a opção "5 - Auditoria" é escolhida
- **THEN** o sistema exibe "Nenhuma ação registrada na auditoria."

#### Scenario: Auditoria preservada entre execuções
- **GIVEN** o sistema usa armazenamento em arquivo
- **WHEN** uma ação é registrada e o sistema é reiniciado
- **THEN** a ação continua na auditoria (arquivo `auditoria.bin`)
