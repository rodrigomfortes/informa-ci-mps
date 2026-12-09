# ADR-0008: Observer para o registro de acessos e a auditoria

- **Status:** aceito
- **Data:** 2026-12-06
- **Requisitos relacionados:** RF12, RF15, NF-MAN-01, NF-SEG-02; Projeto Final

## Contexto

O Projeto Final pede três padrões ainda não usados, ligados ao documento de requisitos. A Visão (§2.3) prevê "registro de auditoria", e o UC13 estava a especificar. Até aqui, cada comando chamava diretamente `GerenciadorDeAcessos.registrar` (RF12). Acrescentar a auditoria do mesmo jeito obrigaria a mudar todos os comandos, e cada novo interessado (por exemplo, um aviso por e-mail no futuro) repetiria isso.

## Decisão

1. **Sujeito:** `NotificadorDeOperacoes`, no pacote `controle`, mantém a lista de observadores (`inscrever`, `cancelarInscricao`) e os avisa em `notificar(EventoDeOperacao)`, na ordem de inscrição. Se um observador falhar, a falha vai para o log e os demais continuam sendo avisados.
2. **Observador:** a interface `ObservadorDeOperacoes`, com `operacaoConcluida(EventoDeOperacao)`. O evento leva a operação, o login do usuário envolvido e um detalhe opcional.
3. **Observadores concretos:** `GerenciadorDeAcessos` registra todo evento como acesso (RF12); `GerenciadorDeAuditoria` guarda só as operações que alteram dados (`TipoDeOperacao.alteraDados`) como `RegistroDeAuditoria` (RF15).
4. **Quem avisa:** cada comando, depois de concluir a operação, chama `notificador.notificar(...)`. Os comandos não conhecem mais o registro de acessos nem a auditoria. A fachada cria o notificador e inscreve os dois observadores.
5. **Armazenamento:** a auditoria segue o padrão Repository (`AuditoriaRepositorio`, em memória e em `auditoria.bin`), criado pela mesma `FabricaDeRepositorios` das outras entidades (ADR-0003). O e-mail não é guardado (NF-SEG-02).

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Cada comando chamar também a auditoria | Repetiria a chamada em todos os comandos, e cada novo interessado exigiria mudar todos de novo |
| Auditoria dentro do `GerenciadorDeAcessos` | Misturaria duas responsabilidades (estatísticas de uso e rastreio de alterações) com regras diferentes sobre o que registrar |
| Auditoria só no arquivo de log (`informaci.log`) | O log é para diagnóstico e não pode ser consultado pelo Administrador no sistema |

## Consequências

- **Positivas:** um novo interessado nas operações é só mais um observador inscrito na fachada, sem mudar os comandos. O registro de acessos continua igual para quem o usa (o relatório da Sprint 4 não mudou).
- **Negativas / riscos:** a ordem dos avisos depende da ordem de inscrição. Os observadores rodam no mesmo fluxo da operação, então um observador lento atrasa a resposta. Sem autenticação, o usuário registrado é o afetado pela ação, não quem a executou.
