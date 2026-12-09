# Proposta: auditoria das ações que alteram dados (Projeto Final)

## Por quê

O Projeto Final pede mais três padrões de projeto, ligados ao documento de requisitos. A Visão (§2.3) prevê a administração das contas "com registro de auditoria", e o UC13 (Registrar ação na auditoria) ainda estava "a especificar". Hoje cada comando chama diretamente o registro de acessos; um segundo interessado, a auditoria, exigiria mudar todos os comandos de novo.

## O que muda

- **RF15 — Registrar e consultar a auditoria** (UC13): cada operação concluída que altera dados é registrada com data, hora, operação, usuário envolvido e um detalhe; o Administrador consulta a auditoria pela opção "5 - Auditoria" do menu principal.
- **Padrão Observer:** os comandos passam a avisar um `NotificadorDeOperacoes`, e o registro de acessos (RF12) e a auditoria (RF15) são observadores inscritos nele.

## Fora do escopo

- Autenticação (UC03): o usuário registrado é o usuário afetado ou o autor da publicação, não quem executou a ação.
- Filtrar ou apagar a auditoria.
- Auditar bloqueio e troca de papel (UC10, UC11), que ainda não existem; quando existirem, basta avisar o notificador.

## Impacto

- Código: `entidade` (`RegistroDeAuditoria`; `TipoDeOperacao.alteraDados`), `controle` (`ObservadorDeOperacoes`, `NotificadorDeOperacoes`, `EventoDeOperacao`, `GerenciadorDeAuditoria`, `AuditoriaRepositorio`, `ListarAuditoriaComando`; comandos e `GerenciadorDeAcessos` adaptados; `listarAuditoria` na fachada), `persistencia` (repositórios da auditoria e fábricas), `fronteira` (opção 5 do menu principal).
- Arquitetura: [ADR-0008](../../../../docs/07-arquitetura/adr/0008-observer-auditoria.md).
