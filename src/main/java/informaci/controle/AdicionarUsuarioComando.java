package informaci.controle;

import informaci.entidade.Papel;
import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;

/** Comando que cadastra um usuário e avisa os observadores (acessos e auditoria). */
final class AdicionarUsuarioComando implements Comando<Usuario> {

    private final GerenciadorDeUsuarios usuarios;
    private final NotificadorDeOperacoes notificador;
    private final String nome;
    private final String email;
    private final String login;
    private final String senha;
    private final Papel papel;

    AdicionarUsuarioComando(GerenciadorDeUsuarios usuarios, NotificadorDeOperacoes notificador,
            String nome, String email, String login, String senha, Papel papel) {
        this.usuarios = usuarios;
        this.notificador = notificador;
        this.nome = nome;
        this.email = email;
        this.login = login;
        this.senha = senha;
        this.papel = papel;
    }

    @Override
    public Usuario executar() {
        Usuario usuario = usuarios.adicionar(nome, email, login, senha, papel);
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.CADASTRO_DE_USUARIO,
                usuario.getLogin(), "Papel: " + usuario.getPapel()));
        return usuario;
    }
}
