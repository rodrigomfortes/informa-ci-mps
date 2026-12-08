package informaci.controle;

import informaci.entidade.Publicacao;
import informaci.entidade.TipoDeOperacao;

import java.util.UUID;

/**
 * Comando que remove uma publicação e avisa os observadores
 * (acessos e auditoria) em nome do autor dela.
 *
 * <p>Se a última edição guardada para o "desfazer" for desta publicação, ela é
 * esquecida, já que não há mais o que restaurar.
 *
 * @see GerenciadorDePublicacoes#remover
 */
final class RemoverPublicacaoComando implements Comando<Void> {

    private final GerenciadorDePublicacoes publicacoes;
    private final NotificadorDeOperacoes notificador;
    private final HistoricoDeEdicaoDePublicacao historico;
    private final UUID id;

    RemoverPublicacaoComando(GerenciadorDePublicacoes publicacoes, NotificadorDeOperacoes notificador,
            HistoricoDeEdicaoDePublicacao historico, UUID id) {
        this.publicacoes = publicacoes;
        this.notificador = notificador;
        this.historico = historico;
        this.id = id;
    }

    @Override
    public Void executar() {
        Publicacao publicacao = publicacoes.buscarPorId(id);
        publicacoes.remover(id);
        historico.descartarSeFor(id);
        notificador.notificar(new EventoDeOperacao(TipoDeOperacao.REMOCAO_DE_PUBLICACAO,
                publicacao.getAutor().getLogin(), "Título: " + publicacao.getTitulo()));
        return null;
    }
}
