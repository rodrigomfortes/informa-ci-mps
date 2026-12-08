package informaci.controle;

import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;

import java.util.List;

/** Comando que lista os usuários e avisa os observadores (acessos e auditoria). */
final class ListarUsuariosComando implements Comando<List<Usuario>> {

    private final GerenciadorDeUsuarios usuarios;
    private final NotificadorDeOperacoes notificador;

    ListarUsuariosComando(GerenciadorDeUsuarios usuarios, NotificadorDeOperacoes notificador) {
        this.usuarios = usuarios;
        this.notificador = notificador;
    }

    @Override
    public List<Usuario> executar() {
        List<Usuario> lista = usuarios.listarTodos();
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.LISTAGEM_DE_USUARIOS, null));
        return lista;
    }
}
