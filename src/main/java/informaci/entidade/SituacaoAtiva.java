package informaci.entidade;

/**
 * Conta ativa: situação de todo usuário recém-cadastrado. Pode ser bloqueada,
 * e o usuário pode publicar (se tiver o papel Publicador).
 */
public final class SituacaoAtiva implements SituacaoDoUsuario {

    private static final long serialVersionUID = 1L;

    /** Única instância: a situação não guarda dados, então basta uma. */
    public static final SituacaoAtiva INSTANCIA = new SituacaoAtiva();

    private SituacaoAtiva() {
    }

    @Override
    public SituacaoDoUsuario bloquear() {
        return SituacaoBloqueada.INSTANCIA;
    }

    @Override
    public SituacaoDoUsuario desbloquear() {
        throw new MudancaDeSituacaoInvalidaException("O usuário já está ativo.");
    }

    @Override
    public boolean podePublicar() {
        return true;
    }

    @Override
    public String getDescricao() {
        return "Ativo";
    }

    /** Mantém a instância única ao ler a situação de um arquivo. */
    private Object readResolve() {
        return INSTANCIA;
    }

    @Override
    public String toString() {
        return getDescricao();
    }
}
