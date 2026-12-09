package informaci.controle;

import informaci.entidade.Categoria;
import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.Papel;
import informaci.entidade.Publicacao;
import informaci.entidade.RegistroDeAuditoria;
import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;
import informaci.persistencia.FabricaDeRepositoriosEmMemoria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Auditoria pela fachada: o Observer avisado a cada operação concluída (RF15). */
class AuditoriaNaFachadaTest {

    private static final String EMAIL = "coordenacao@ci.ufpb.br";
    private static final DadosDaPublicacao AVISO =
            new DadosDaPublicacao("Aviso", "Texto do aviso.", Categoria.COMUNICADO, null, null);

    private FacadeSingletonController fachada;

    @BeforeEach
    void inicializarFachada() {
        fachada = FacadeSingletonController.inicializar(new FabricaDeRepositoriosEmMemoria(), new NullLog());
    }

    @AfterEach
    void encerrarFachada() {
        FacadeSingletonController.encerrar();
    }

    private List<TipoDeOperacao> operacoesAuditadas() {
        return fachada.listarAuditoria().stream().map(RegistroDeAuditoria::operacao).toList();
    }

    @Test
    void deve_auditar_as_acoes_que_alteram_dados_na_ordem() {
        Usuario autor = fachada.adicionarUsuario("Coordenação", EMAIL, "coordenacao", "Senha@123", Papel.PUBLICADOR);
        Publicacao publicacao = fachada.publicar(EMAIL, AVISO);
        fachada.editarPublicacao(publicacao.getId(),
                new DadosDaPublicacao("Aviso corrigido", "Texto.", Categoria.COMUNICADO, null, null));
        fachada.desfazerUltimaEdicaoDePublicacao();
        fachada.removerPublicacao(publicacao.getId());
        fachada.removerUsuario(autor.getId());

        assertEquals(List.of(TipoDeOperacao.CADASTRO_DE_USUARIO, TipoDeOperacao.PUBLICACAO,
                TipoDeOperacao.EDICAO_DE_PUBLICACAO, TipoDeOperacao.DESFAZER_EDICAO_DE_PUBLICACAO,
                TipoDeOperacao.REMOCAO_DE_PUBLICACAO, TipoDeOperacao.REMOCAO_DE_USUARIO), operacoesAuditadas());
        assertTrue(fachada.listarAuditoria().stream().allMatch(registro -> "coordenacao".equals(registro.login())));
    }

    @Test
    void deve_guardar_o_detalhe_da_acao() {
        fachada.adicionarUsuario("Coordenação", EMAIL, "coordenacao", "Senha@123", Papel.PUBLICADOR);
        fachada.publicar(EMAIL, AVISO);

        List<RegistroDeAuditoria> auditoria = fachada.listarAuditoria();

        assertEquals("Papel: PUBLICADOR", auditoria.get(0).getDetalhe().orElseThrow());
        assertEquals("Título: Aviso", auditoria.get(1).getDetalhe().orElseThrow());
    }

    @Test
    void nao_deve_auditar_consultas() {
        fachada.listarUsuarios();
        fachada.listarFeed();

        assertTrue(fachada.listarAuditoria().isEmpty());
    }

    @Test
    void nao_deve_auditar_operacao_recusada() {
        assertThrows(UsuarioNaoEncontradoException.class, () -> fachada.publicar("ninguem@ci.ufpb.br", AVISO));

        assertTrue(fachada.listarAuditoria().isEmpty());
    }

    @Test
    void o_registro_de_acessos_continua_recebendo_todas_as_operacoes() {
        fachada.adicionarUsuario("Coordenação", EMAIL, "coordenacao", "Senha@123", Papel.PUBLICADOR);
        fachada.listarFeed();

        String relatorio = new String(fachada.gerarRelatorioDeAcessos(FormatoDeRelatorio.HTML), StandardCharsets.UTF_8);

        assertTrue(relatorio.contains("<p>Total de acessos: 2</p>"));
        assertEquals(1, fachada.listarAuditoria().size());
    }
}
