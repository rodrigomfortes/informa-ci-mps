package informaci.controle;

import informaci.entidade.RegistroDeAuditoria;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Registra na auditoria as ações que alteram dados (RF15, UC13).
 *
 * <p>É um observador do padrão <strong>Observer</strong>: inscrito no
 * {@link NotificadorDeOperacoes}, recebe todas as operações concluídas e
 * guarda só as que alteram dados; as consultas são ignoradas.
 *
 * <p>Recebe um {@link Clock} para que os testes controlem o horário dos
 * registros.
 */
public class GerenciadorDeAuditoria implements ObservadorDeOperacoes {

    private final AuditoriaRepositorio repositorio;
    private final ServicoDeLog log;
    private final Clock relogio;

    public GerenciadorDeAuditoria(AuditoriaRepositorio repositorio, ServicoDeLog log, Clock relogio) {
        this.repositorio = Objects.requireNonNull(repositorio, "O repositório da auditoria é obrigatório.");
        this.log = Objects.requireNonNull(log, "O serviço de log é obrigatório.");
        this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório.");
    }

    /**
     * Guarda a ação, se ela alterar dados. Uma falha ao guardar vai para o log
     * e não desfaz a operação, que já foi concluída.
     */
    @Override
    public void operacaoConcluida(EventoDeOperacao evento) {
        if (!evento.operacao().alteraDados()) {
            return;
        }
        RegistroDeAuditoria registro = new RegistroDeAuditoria(
                LocalDateTime.now(relogio), evento.operacao(), evento.login(), evento.detalhe());
        try {
            repositorio.salvar(registro);
        } catch (RuntimeException e) {
            log.erro("Não foi possível registrar na auditoria " + evento.operacao() + ".", e);
        }
    }

    /** Todas as ações registradas, da mais antiga para a mais recente. */
    public List<RegistroDeAuditoria> listarRegistros() {
        return repositorio.listarTodos();
    }
}
