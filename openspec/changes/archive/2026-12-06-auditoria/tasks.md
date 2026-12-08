# Tarefas: auditoria das ações que alteram dados

- [x] 1. `RegistroDeAuditoria` e `TipoDeOperacao.alteraDados` (entidade)
- [x] 2. Observer: `ObservadorDeOperacoes`, `NotificadorDeOperacoes` e `EventoDeOperacao`
- [x] 3. Comandos avisam o notificador; `GerenciadorDeAcessos` vira observador
- [x] 4. `GerenciadorDeAuditoria` (observador) e `AuditoriaRepositorio` em memória e em arquivo, criados pelas fábricas
- [x] 5. `listarAuditoria` na fachada e opção "5 - Auditoria" no menu principal
- [x] 6. Testes de cada cenário de RF15
- [x] 7. ADR-0008 e UC13 como implementado
