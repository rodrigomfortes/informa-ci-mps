package informaci.entidade;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Padrão State: o usuário (contexto) repassa o bloqueio à sua situação. */
class SituacaoDoUsuarioTest {

    private static Usuario novoUsuario() {
        return new Usuario("Ana Souza", "ana@academico.ufpb.br", "anasouza", "Senha@123", Papel.PUBLICADOR);
    }

    @Test
    void usuario_novo_deve_comecar_ativo_e_poder_publicar() {
        Usuario usuario = novoUsuario();

        assertSame(SituacaoAtiva.INSTANCIA, usuario.getSituacao());
        assertTrue(usuario.podePublicar());
    }

    @Test
    void bloquear_deve_levar_a_situacao_bloqueada_sem_mudar_a_identidade() {
        Usuario usuario = novoUsuario();

        Usuario bloqueado = usuario.bloquear();

        assertSame(SituacaoBloqueada.INSTANCIA, bloqueado.getSituacao());
        assertFalse(bloqueado.podePublicar());
        assertEquals(usuario, bloqueado);
        assertSame(SituacaoAtiva.INSTANCIA, usuario.getSituacao());
    }

    @Test
    void desbloquear_deve_voltar_a_situacao_ativa() {
        Usuario ativo = novoUsuario().bloquear().desbloquear();

        assertSame(SituacaoAtiva.INSTANCIA, ativo.getSituacao());
        assertTrue(ativo.podePublicar());
    }

    @Test
    void deve_recusar_bloquear_quem_ja_esta_bloqueado() {
        Usuario bloqueado = novoUsuario().bloquear();

        MudancaDeSituacaoInvalidaException erro =
                assertThrows(MudancaDeSituacaoInvalidaException.class, bloqueado::bloquear);
        assertEquals("O usuário já está bloqueado.", erro.getMessage());
    }

    @Test
    void deve_recusar_desbloquear_quem_ja_esta_ativo() {
        MudancaDeSituacaoInvalidaException erro =
                assertThrows(MudancaDeSituacaoInvalidaException.class, novoUsuario()::desbloquear);
        assertEquals("O usuário já está ativo.", erro.getMessage());
    }

    @Test
    void editar_os_dados_deve_manter_a_situacao() {
        Usuario bloqueado = novoUsuario().bloquear();

        Usuario editado = bloqueado.comDados(new DadosDoUsuario(
                "Ana Souza Lima", "ana@academico.ufpb.br", "anasouza", "Senha@123", Papel.PUBLICADOR));

        assertSame(SituacaoBloqueada.INSTANCIA, editado.getSituacao());
    }

    @Test
    void descricoes_das_situacoes() {
        assertEquals("Ativo", SituacaoAtiva.INSTANCIA.getDescricao());
        assertEquals("Bloqueado", SituacaoBloqueada.INSTANCIA.getDescricao());
    }

    @Test
    void publicador_bloqueado_nao_pode_publicar() {
        Usuario bloqueado = novoUsuario().bloquear();
        DadosDaPublicacao dados = new DadosDaPublicacao("Aviso", "Texto.", Categoria.COMUNICADO, null, null);

        PublicacaoInvalidaException erro =
                assertThrows(PublicacaoInvalidaException.class, () -> new Publicacao(bloqueado, dados));
        assertEquals("O usuário anasouza está bloqueado e não pode publicar.", erro.getMessage());
    }

    @Test
    void situacao_deve_continuar_unica_depois_de_gravada_e_lida() throws IOException, ClassNotFoundException {
        Usuario lido = gravarELer(novoUsuario().bloquear());

        assertSame(SituacaoBloqueada.INSTANCIA, lido.getSituacao());
        assertSame(SituacaoAtiva.INSTANCIA, lido.desbloquear().getSituacao());
    }

    private static Usuario gravarELer(Usuario usuario) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream saida = new ObjectOutputStream(bytes)) {
            saida.writeObject(usuario);
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (Usuario) entrada.readObject();
        }
    }
}
