package informaci.entidade;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Uma ação registrada na auditoria (RF15, UC13): o que foi alterado no
 * sistema, quando e qual usuário estava envolvido.
 *
 * <p>Como no registro de acesso, o usuário envolvido é o usuário afetado ou o
 * autor da publicação, já que ainda não há autenticação (UC03). O e-mail não é
 * guardado (NF-SEG-02).
 *
 * @param login   login do usuário envolvido
 * @param detalhe informação complementar, como o título da publicação, ou
 *                {@code null} se não houver
 */
public record RegistroDeAuditoria(LocalDateTime momento, TipoDeOperacao operacao, String login, String detalhe)
        implements Serializable {

    public RegistroDeAuditoria {
        Objects.requireNonNull(momento, "O momento da ação é obrigatório.");
        Objects.requireNonNull(operacao, "A operação auditada é obrigatória.");
        if (!operacao.alteraDados()) {
            throw new IllegalArgumentException("Só operações que alteram dados entram na auditoria.");
        }
    }

    public Optional<String> getDetalhe() {
        return Optional.ofNullable(detalhe);
    }
}
