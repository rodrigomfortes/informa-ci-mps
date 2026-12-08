package informaci.entidade;

/**
 * Conta bloqueada pelo Administrador. Pode ser desbloqueada, e o usuário não
 * pode publicar enquanto estiver nesta situação.
 */
public final class SituacaoBloqueada implements SituacaoDoUsuario {

    private static final long serialVersionUID = 1L;

    /** Única instância: a situação não guarda dados, então basta uma. */
    public static final SituacaoBloqueada INSTANCIA = new SituacaoBloqueada();

    private SituacaoBloqueada() {
    }

    @Override
    public SituacaoDoUsuario bloquear() {
        throw new MudancaDeSituacaoInvalidaException("O usuário já está bloqueado.");
    }

    @Override
    public SituacaoDoUsuario desbloquear() {
        return SituacaoAtiva.INSTANCIA;
    }

    @Override
    public boolean podePublicar() {
        return false;
    }

    @Override
    public String getDescricao() {
        return "Bloqueado";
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
