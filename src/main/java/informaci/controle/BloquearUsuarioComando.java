package informaci.controle;

import informaci.entidade.MudancaDeSituacaoInvalidaException;
import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;

import java.util.UUID;

/**
 * Comando que bloqueia um usuário (UC10) e avisa os observadores (acessos e
 * auditoria).
 *
 * @throws UsuarioNaoEncontradoException      se não houver usuário com essa identidade
 * @throws MudancaDeSituacaoInvalidaException se o usuário já estiver bloqueado
 */
final class BloquearUsuarioComando implements Comando<Usuario> {

    private final GerenciadorDeUsuarios usuarios;
    private final NotificadorDeOperacoes notificador;
    private final UUID id;

    BloquearUsuarioComando(GerenciadorDeUsuarios usuarios, NotificadorDeOperacoes notificador, UUID id) {
        this.usuarios = usuarios;
        this.notificador = notificador;
        this.id = id;
    }

    @Override
    public Usuario executar() {
        Usuario bloqueado = usuarios.bloquear(id);
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.BLOQUEIO_DE_USUARIO, bloqueado.getLogin()));
        return bloqueado;
    }
}
