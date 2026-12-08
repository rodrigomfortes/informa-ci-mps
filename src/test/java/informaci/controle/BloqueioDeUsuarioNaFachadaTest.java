package informaci.controle;

import informaci.entidade.Categoria;
import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.MudancaDeSituacaoInvalidaException;
import informaci.entidade.Papel;
import informaci.entidade.PublicacaoInvalidaException;
import informaci.entidade.RegistroDeAuditoria;
import informaci.entidade.SituacaoAtiva;
import informaci.entidade.SituacaoBloqueada;
import informaci.entidade.TipoDeOperacao;
import informaci.entidade.Usuario;
import informaci.persistencia.FabricaDeRepositoriosEmArquivo;
import informaci.persistencia.FabricaDeRepositoriosEmMemoria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Bloquear e desbloquear usuário pela fachada (UC10, padrão State). */
class BloqueioDeUsuarioNaFachadaTest {

    private static final String EMAIL = "coordenacao@ci.ufpb.br";
    private static final DadosDaPublicacao AVISO =
            new DadosDaPublicacao("Aviso", "Texto do aviso.", Categoria.COMUNICADO, null, null);

    @TempDir
    Path pasta;

    @AfterEach
    void encerrarFachada() {
        FacadeSingletonController.encerrar();
    }

    private static FacadeSingletonController fachadaEmMemoria() {
        return FacadeSingletonController.inicializar(new FabricaDeRepositoriosEmMemoria(), new NullLog());
    }

    private static Usuario cadastrarPublicador(FacadeSingletonController fachada) {
        return fachada.adicionarUsuario("Coordenação", EMAIL, "coordenacao", "Senha@123", Papel.PUBLICADOR);
    }

    private static List<TipoDeOperacao> operacoesAuditadas(FacadeSingletonController fachada) {
        return fachada.listarAuditoria().stream().map(RegistroDeAuditoria::operacao).toList();
    }

    @Test
    void deve_bloquear_e_registrar_na_auditoria() {
        FacadeSingletonController fachada = fachadaEmMemoria();
        Usuario usuario = cadastrarPublicador(fachada);

        Usuario bloqueado = fachada.bloquearUsuario(usuario.getId());

        assertSame(SituacaoBloqueada.INSTANCIA, bloqueado.getSituacao());
        assertSame(SituacaoBloqueada.INSTANCIA, fachada.listarUsuarios().get(0).getSituacao());
        assertEquals(List.of(TipoDeOperacao.CADASTRO_DE_USUARIO, TipoDeOperacao.BLOQUEIO_DE_USUARIO),
                operacoesAuditadas(fachada));
    }

    @Test
    void usuario_bloqueado_nao_pode_publicar() {
        FacadeSingletonController fachada = fachadaEmMemoria();
        fachada.bloquearUsuario(cadastrarPublicador(fachada).getId());

        assertThrows(PublicacaoInvalidaException.class, () -> fachada.publicar(EMAIL, AVISO));
        assertTrue(fachada.listarFeed().isEmpty());
    }

    @Test
    void usuario_desbloqueado_volta_a_publicar() {
        FacadeSingletonController fachada = fachadaEmMemoria();
        UUID id = cadastrarPublicador(fachada).getId();
        fachada.bloquearUsuario(id);

        Usuario ativo = fachada.desbloquearUsuario(id);
        fachada.publicar(EMAIL, AVISO);

        assertSame(SituacaoAtiva.INSTANCIA, ativo.getSituacao());
        assertEquals(1, fachada.quantidadeDePublicacoes());
        assertEquals(List.of(TipoDeOperacao.CADASTRO_DE_USUARIO, TipoDeOperacao.BLOQUEIO_DE_USUARIO,
                TipoDeOperacao.DESBLOQUEIO_DE_USUARIO, TipoDeOperacao.PUBLICACAO), operacoesAuditadas(fachada));
    }

    @Test
    void pedido_invalido_para_a_situacao_nao_deve_ser_auditado() {
        FacadeSingletonController fachada = fachadaEmMemoria();
        UUID id = cadastrarPublicador(fachada).getId();

        assertThrows(MudancaDeSituacaoInvalidaException.class, () -> fachada.desbloquearUsuario(id));
        fachada.bloquearUsuario(id);
        assertThrows(MudancaDeSituacaoInvalidaException.class, () -> fachada.bloquearUsuario(id));

        assertEquals(List.of(TipoDeOperacao.CADASTRO_DE_USUARIO, TipoDeOperacao.BLOQUEIO_DE_USUARIO),
                operacoesAuditadas(fachada));
    }

    @Test
    void deve_recusar_usuario_inexistente() {
        FacadeSingletonController fachada = fachadaEmMemoria();

        assertThrows(UsuarioNaoEncontradoException.class, () -> fachada.bloquearUsuario(UUID.randomUUID()));
    }

    @Test
    void bloqueio_deve_ser_mantido_entre_execucoes() {
        FacadeSingletonController fachada = FacadeSingletonController.inicializar(
                new FabricaDeRepositoriosEmArquivo(pasta), new NullLog());
        fachada.bloquearUsuario(cadastrarPublicador(fachada).getId());
        FacadeSingletonController.encerrar();

        FacadeSingletonController reaberta = FacadeSingletonController.inicializar(
                new FabricaDeRepositoriosEmArquivo(pasta), new NullLog());

        assertSame(SituacaoBloqueada.INSTANCIA, reaberta.listarUsuarios().get(0).getSituacao());
    }
}
