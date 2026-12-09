package informaci.controle;

import informaci.entidade.Publicacao;
import informaci.entidade.TipoDeOperacao;

import java.util.List;

/** Comando que lista o feed de publicações e avisa os observadores (acessos e auditoria). */
final class ListarFeedComando implements Comando<List<Publicacao>> {

    private final GerenciadorDePublicacoes publicacoes;
    private final NotificadorDeOperacoes notificador;

    ListarFeedComando(GerenciadorDePublicacoes publicacoes, NotificadorDeOperacoes notificador) {
        this.publicacoes = publicacoes;
        this.notificador = notificador;
    }

    @Override
    public List<Publicacao> executar() {
        List<Publicacao> feed = publicacoes.listarFeed();
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.CONSULTA_AO_FEED, null));
        return feed;
    }
}
