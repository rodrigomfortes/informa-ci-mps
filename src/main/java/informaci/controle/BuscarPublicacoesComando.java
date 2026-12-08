package informaci.controle;

import informaci.entidade.Publicacao;
import informaci.entidade.TipoDeOperacao;

import java.util.List;

/**
 * Comando que busca publicações com o critério escolhido (UC18) e avisa os
 * observadores. Por ser uma consulta, conta como acesso, mas não entra na
 * auditoria.
 */
final class BuscarPublicacoesComando implements Comando<List<Publicacao>> {

    private final GerenciadorDePublicacoes publicacoes;
    private final NotificadorDeOperacoes notificador;
    private final EstrategiaDeBusca estrategia;

    BuscarPublicacoesComando(GerenciadorDePublicacoes publicacoes, NotificadorDeOperacoes notificador,
            EstrategiaDeBusca estrategia) {
        this.publicacoes = publicacoes;
        this.notificador = notificador;
        this.estrategia = estrategia;
    }

    @Override
    public List<Publicacao> executar() {
        List<Publicacao> encontradas = publicacoes.buscar(estrategia);
        notificador.notificar(new EventoDeOperacao(
                TipoDeOperacao.BUSCA_DE_PUBLICACOES, null, "Critério: " + estrategia.getDescricao()));
        return encontradas;
    }
}
