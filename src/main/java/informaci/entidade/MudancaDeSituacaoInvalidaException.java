package informaci.entidade;

/**
 * Sinaliza um pedido que não faz sentido na situação atual do usuário:
 * bloquear quem já está bloqueado ou desbloquear quem já está ativo.
 */
public class MudancaDeSituacaoInvalidaException extends IllegalStateException {

    public MudancaDeSituacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
