package informaci.controle;

import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.Publicacao;
import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;

/**
 * Comando que publica em nome do usuário com o e-mail informado e avisa
 * os observadores (acessos e auditoria).
 *
 * @throws UsuarioNaoEncontradoException se nenhum usuário tiver esse e-mail
 */
final class PublicarComando implements Comando<Publicacao> {

    private final GerenciadorDeUsuarios usuarios;
    private final GerenciadorDePublicacoes publicacoes;
    private final NotificadorDeOperacoes notificador;
    private final String emailDoAutor;
    private final DadosDaPublicacao dados;

    PublicarComando(GerenciadorDeUsuarios usuarios, GerenciadorDePublicacoes publicacoes,
            NotificadorDeOperacoes notificador, String emailDoAutor, DadosDaPublicacao dados) {
        this.usuarios = usuarios;
        this.publicacoes = publicacoes;
        this.notificador = notificador;
        this.emailDoAutor = emailDoAutor;
        this.dados = dados;
    }

    @Override
    public Publicacao executar() {
        Usuario autor = usuarios.buscarPorEmail(emailDoAutor);
        Publicacao publicacao = publicacoes.publicar(autor, dados);
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.PUBLICACAO,
                autor.getLogin(), "Título: " + publicacao.getTitulo()));
        return publicacao;
    }
}
