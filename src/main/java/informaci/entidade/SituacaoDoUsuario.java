package informaci.entidade;

import java.io.Serializable;

/**
 * Situação da conta de um usuário: ativa ou bloqueada (padrão State, UC10).
 *
 * <p>O {@link Usuario} é o contexto: ele guarda a situação atual e repassa a
 * ela as perguntas e os pedidos que dependem de a conta estar ativa ou
 * bloqueada. Cada situação concreta ({@link SituacaoAtiva} e
 * {@link SituacaoBloqueada}) responde do seu jeito e diz qual é a próxima
 * situação, sem que o usuário precise de {@code if} sobre o estado.
 */
public sealed interface SituacaoDoUsuario extends Serializable permits SituacaoAtiva, SituacaoBloqueada {

    /**
     * @return a situação depois do bloqueio
     * @throws MudancaDeSituacaoInvalidaException se a conta já estiver bloqueada
     */
    SituacaoDoUsuario bloquear();

    /**
     * @return a situação depois do desbloqueio
     * @throws MudancaDeSituacaoInvalidaException se a conta já estiver ativa
     */
    SituacaoDoUsuario desbloquear();

    /** Se o usuário pode criar publicações nesta situação (além de ter o papel Publicador). */
    boolean podePublicar();

    /** Nome da situação como aparece nas telas. */
    String getDescricao();
}
