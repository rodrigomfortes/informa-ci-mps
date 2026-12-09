package informaci.controle;

import informaci.entidade.RegistroDeAuditoria;
import informaci.entidade.TipoDeOperacao;
import informaci.persistencia.AuditoriaRepositorioEmMemoria;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Observador que registra na auditoria as ações que alteram dados. */
class GerenciadorDeAuditoriaTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 6, 15, 30);
    private static final Clock RELOGIO = Clock.fixed(AGORA.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private final AuditoriaRepositorioEmMemoria repositorio = new AuditoriaRepositorioEmMemoria();
    private final GerenciadorDeAuditoria auditoria = new GerenciadorDeAuditoria(repositorio, new NullLog(), RELOGIO);

    @Test
    void deve_registrar_acao_que_altera_dados_com_horario_usuario_e_detalhe() {
        auditoria.operacaoConcluida(
                new EventoDeOperacao(TipoDeOperacao.REMOCAO_DE_PUBLICACAO, "coordenacao", "Título: Aviso"));

        assertEquals(List.of(new RegistroDeAuditoria(
                        AGORA, TipoDeOperacao.REMOCAO_DE_PUBLICACAO, "coordenacao", "Título: Aviso")),
                auditoria.listarRegistros());
    }

    @Test
    void deve_ignorar_consultas() {
        auditoria.operacaoConcluida(new EventoDeOperacao(TipoDeOperacao.CONSULTA_AO_FEED, null));
        auditoria.operacaoConcluida(new EventoDeOperacao(TipoDeOperacao.LISTAGEM_DE_USUARIOS, null));

        assertTrue(auditoria.listarRegistros().isEmpty());
    }

    @Test
    void falha_ao_gravar_nao_deve_interromper_a_operacao() {
        AuditoriaRepositorio quebrado = new AuditoriaRepositorio() {
            @Override
            public void salvar(RegistroDeAuditoria registro) {
                throw new IllegalStateException("disco cheio");
            }

            @Override
            public List<RegistroDeAuditoria> listarTodos() {
                return List.of();
            }
        };
        GerenciadorDeAuditoria comFalha = new GerenciadorDeAuditoria(quebrado, new NullLog(), RELOGIO);

        assertDoesNotThrow(() -> comFalha.operacaoConcluida(
                new EventoDeOperacao(TipoDeOperacao.CADASTRO_DE_USUARIO, "ana", "Papel: MEMBRO")));
    }

    @Test
    void registro_de_auditoria_deve_recusar_consulta() {
        assertThrows(IllegalArgumentException.class,
                () -> new RegistroDeAuditoria(AGORA, TipoDeOperacao.CONSULTA_AO_FEED, null, null));
    }

    @Test
    void tipos_de_operacao_que_alteram_dados() {
        for (TipoDeOperacao operacao : TipoDeOperacao.values()) {
            boolean consulta = operacao == TipoDeOperacao.CONSULTA_AO_FEED
                    || operacao == TipoDeOperacao.LISTAGEM_DE_USUARIOS
                    || operacao == TipoDeOperacao.BUSCA_DE_PUBLICACOES;
            assertEquals(!consulta, operacao.alteraDados(), operacao.name());
        }
    }
}
