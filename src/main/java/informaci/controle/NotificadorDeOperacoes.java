package informaci.controle;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sujeito (subject) do padrão <strong>Observer</strong>: mantém a lista de
 * {@link ObservadorDeOperacoes} e avisa todos eles quando um comando conclui
 * uma operação.
 *
 * <p>Os comandos só conhecem o notificador, e não quem está interessado no
 * que eles fazem. Assim o registro de acessos e a auditoria ficam fora dos
 * comandos, e um novo interessado não exige mudar nenhum comando.
 *
 * <p>Os observadores são avisados na ordem em que foram inscritos. Se um
 * deles falhar, a falha vai para o log e os demais continuam sendo avisados:
 * a operação já foi concluída e não deve ser desfeita por isso.
 */
public class NotificadorDeOperacoes {

    private final List<ObservadorDeOperacoes> observadores = new CopyOnWriteArrayList<>();
    private final ServicoDeLog log;

    public NotificadorDeOperacoes(ServicoDeLog log) {
        this.log = Objects.requireNonNull(log, "O serviço de log é obrigatório.");
    }

    /** Passa a avisar o observador; inscrever o mesmo observador duas vezes não tem efeito. */
    public void inscrever(ObservadorDeOperacoes observador) {
        Objects.requireNonNull(observador, "O observador é obrigatório.");
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /** Deixa de avisar o observador. */
    public void cancelarInscricao(ObservadorDeOperacoes observador) {
        observadores.remove(observador);
    }

    /** Avisa todos os observadores inscritos de que a operação foi concluída. */
    public void notificar(EventoDeOperacao evento) {
        Objects.requireNonNull(evento, "O evento é obrigatório.");
        for (ObservadorDeOperacoes observador : observadores) {
            try {
                observador.operacaoConcluida(evento);
            } catch (RuntimeException e) {
                log.erro("Falha ao avisar " + observador.getClass().getSimpleName()
                        + " sobre " + evento.operacao() + ".", e);
            }
        }
    }

    /** Quantos observadores estão inscritos. */
    public int quantidadeDeObservadores() {
        return observadores.size();
    }
}
