# ADR-0009: State para a situação do usuário (ativo ou bloqueado)

- **Status:** aceito
- **Data:** 2026-12-07
- **Requisitos relacionados:** RF16, RF15, NF-MAN-01; Projeto Final

## Contexto

O Projeto Final pede três padrões ainda não usados, ligados ao documento de requisitos. O UC10 (Bloquear ou desbloquear usuário) estava a especificar, e a Visão aponta como problema do Administrador não ter como bloquear contas mal usadas (P6). O que um usuário pode fazer passa a depender da situação da conta: bloquear só faz sentido para quem está ativo, desbloquear só para quem está bloqueado, e só quem está ativo pode publicar. Com a autenticação (UC03), o login também vai depender disso.

## Decisão

1. **Estado:** a interface selada `SituacaoDoUsuario`, no pacote `entidade`, com `bloquear()`, `desbloquear()`, `podePublicar()` e `getDescricao()`.
2. **Estados concretos:** `SituacaoAtiva` e `SituacaoBloqueada`. Cada um responde do seu jeito e devolve a próxima situação; um pedido sem sentido (bloquear quem já está bloqueado) lança `MudancaDeSituacaoInvalidaException`. Como não guardam dados, cada um tem uma única instância (`INSTANCIA`), mantida também ao ler o arquivo (`readResolve`).
3. **Contexto:** `Usuario` guarda a situação e repassa a ela `bloquear()`, `desbloquear()` e `podePublicar()`, sem `if` sobre o estado. Como o usuário é imutável, bloquear ou desbloquear devolve uma nova instância com a mesma identidade; editar os dados mantém a situação.
4. **Quem usa:** `Publicacao` recusa autor que não pode publicar. `GerenciadorDeUsuarios` grava o usuário com a nova situação, e os comandos `BloquearUsuarioComando` e `DesbloquearUsuarioComando` avisam o notificador, de modo que as duas ações entram no registro de acessos e na auditoria (ADR-0008).
5. **Compatibilidade:** usuários gravados em `usuarios.bin` antes desta mudança não têm situação; `getSituacao()` os trata como ativos.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Um `boolean bloqueado` no usuário | Cada regra nova (publicar, entrar no sistema) viraria mais um `if` espalhado por quem usa o usuário |
| Um `enum` de situação com `switch` | Mesmo problema: o comportamento ficaria fora da situação, em `switch` repetidos |
| Situação mutável dentro do usuário | Quebraria a imutabilidade de `Usuario`, usada pelo repositório e pelo Memento das publicações |

## Consequências

- **Positivas:** uma regra nova que dependa da situação é um método a mais nas duas classes; uma situação nova (por exemplo, "suspenso até uma data") é uma classe a mais, sem mudar quem pergunta. As transições inválidas ficam num lugar só.
- **Negativas / riscos:** mais três classes para uma regra que hoje é simples. A tela ainda precisa saber a situação para escolher a pergunta (bloquear ou desbloquear). Sem autenticação, o bloqueio ainda não impede o acesso, só a publicação.
