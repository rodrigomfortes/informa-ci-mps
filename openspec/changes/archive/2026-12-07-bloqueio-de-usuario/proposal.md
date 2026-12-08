# Proposta: bloquear e desbloquear usuário (Projeto Final)

## Por quê

O Projeto Final pede mais três padrões de projeto, ligados ao documento de requisitos. A Visão (§2.3) prevê a administração das contas com bloqueio, e o problema P6 do Administrador é não ter "como bloquear contas mal usadas". O UC10 (Bloquear ou desbloquear usuário) ainda estava "a especificar".

## O que muda

- **RF16 — Bloquear e desbloquear usuário** (UC10): o Administrador bloqueia ou desbloqueia um usuário pela opção "5 - Bloquear ou desbloquear usuário" da tela de usuários; a listagem mostra a situação de cada um; um usuário bloqueado não pode publicar; as duas ações entram na auditoria (RF15).
- **Padrão State:** o `Usuario` guarda a sua situação (`SituacaoAtiva` ou `SituacaoBloqueada`) e repassa a ela o bloqueio, o desbloqueio e a pergunta "pode publicar?".

## Fora do escopo

- Autenticação (UC03): bloquear o login virá junto com ela, como mais uma pergunta às situações.
- Alterar papel (UC11).
- Motivo e prazo do bloqueio.

## Impacto

- Código: `entidade` (`SituacaoDoUsuario`, `SituacaoAtiva`, `SituacaoBloqueada`, `MudancaDeSituacaoInvalidaException`; `Usuario` como contexto; `Publicacao` recusa autor bloqueado; `TipoDeOperacao` com bloqueio e desbloqueio), `controle` (`bloquear` e `desbloquear` no `GerenciadorDeUsuarios`, comandos e métodos na fachada), `fronteira` (opção 5 da tela de usuários e situação na listagem).
- Dados: `usuarios.bin` gravado antes desta mudança continua sendo lido; esses usuários aparecem como ativos.
- Arquitetura: [ADR-0009](../../../../docs/07-arquitetura/adr/0009-state-situacao-do-usuario.md).
