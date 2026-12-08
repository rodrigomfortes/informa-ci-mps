package informaci.controle;

import informaci.entidade.TipoDeOperacao;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sujeito do padrão Observer. */
class NotificadorDeOperacoesTest {

    private static final EventoDeOperacao PUBLICACAO =
            new EventoDeOperacao(TipoDeOperacao.PUBLICACAO, "coordenacao", "Título: Aviso");

    /** Log que guarda as mensagens de erro, para conferir o que foi registrado. */
    private static final class LogDeErros implements ServicoDeLog {
        final List<String> erros = new ArrayList<>();

        @Override
        public void info(String mensagem) {
        }

        @Override
        public void aviso(String mensagem) {
        }

        @Override
        public void erro(String mensagem, Throwable causa) {
            erros.add(mensagem);
        }
    }

    private final LogDeErros log = new LogDeErros();
    private final NotificadorDeOperacoes notificador = new NotificadorDeOperacoes(log);

    @Test
    void deve_avisar_todos_os_observadores_na_ordem_de_inscricao() {
        List<String> avisos = new ArrayList<>();
        notificador.inscrever(evento -> avisos.add("primeiro: " + evento.operacao()));
        notificador.inscrever(evento -> avisos.add("segundo: " + evento.operacao()));

        notificador.notificar(PUBLICACAO);

        assertEquals(List.of("primeiro: PUBLICACAO", "segundo: PUBLICACAO"), avisos);
    }

    @Test
    void deve_entregar_o_evento_recebido() {
        List<EventoDeOperacao> recebidos = new ArrayList<>();
        notificador.inscrever(recebidos::add);

        notificador.notificar(PUBLICACAO);

        assertEquals(List.of(PUBLICACAO), recebidos);
    }

    @Test
    void nao_deve_inscrever_o_mesmo_observador_duas_vezes() {
        List<EventoDeOperacao> recebidos = new ArrayList<>();
        ObservadorDeOperacoes observador = recebidos::add;
        notificador.inscrever(observador);
        notificador.inscrever(observador);

        notificador.notificar(PUBLICACAO);

        assertEquals(1, notificador.quantidadeDeObservadores());
        assertEquals(1, recebidos.size());
    }

    @Test
    void deve_parar_de_avisar_quem_cancelou_a_inscricao() {
        List<EventoDeOperacao> recebidos = new ArrayList<>();
        ObservadorDeOperacoes observador = recebidos::add;
        notificador.inscrever(observador);
        notificador.cancelarInscricao(observador);

        notificador.notificar(PUBLICACAO);

        assertTrue(recebidos.isEmpty());
    }

    @Test
    void falha_de_um_observador_nao_deve_impedir_os_demais() {
        List<EventoDeOperacao> recebidos = new ArrayList<>();
        notificador.inscrever(evento -> {
            throw new IllegalStateException("arquivo cheio");
        });
        notificador.inscrever(recebidos::add);

        notificador.notificar(PUBLICACAO);

        assertEquals(List.of(PUBLICACAO), recebidos);
        assertEquals(1, log.erros.size());
        assertTrue(log.erros.get(0).contains("PUBLICACAO"));
    }

    @Test
    void deve_recusar_observador_e_evento_nulos() {
        assertThrows(NullPointerException.class, () -> notificador.inscrever(null));
        assertThrows(NullPointerException.class, () -> notificador.notificar(null));
    }
}
