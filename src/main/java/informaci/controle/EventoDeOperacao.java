package informaci.controle;

import informaci.entidade.TipoDeOperacao;

import java.util.Objects;

/**
 * Aviso de que uma operação da camada de negócio foi concluída com sucesso,
 * enviado pelo {@link NotificadorDeOperacoes} aos observadores (padrão
 * Observer).
 *
 * @param login   login do usuário envolvido, ou {@code null} se não houver
 * @param detalhe informação complementar para a auditoria, ou {@code null}
 */
public record EventoDeOperacao(TipoDeOperacao operacao, String login, String detalhe) {

    public EventoDeOperacao {
        Objects.requireNonNull(operacao, "A operação é obrigatória.");
    }

    /** Evento sem detalhe, como as consultas. */
    public EventoDeOperacao(TipoDeOperacao operacao, String login) {
        this(operacao, login, null);
    }
}
