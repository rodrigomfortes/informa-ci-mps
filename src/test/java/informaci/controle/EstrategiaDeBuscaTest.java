package informaci.controle;

import informaci.entidade.Categoria;
import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.Papel;
import informaci.entidade.Publicacao;
import informaci.entidade.Usuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Cada critério de busca (estratégia) decide sozinho se a publicação atende. */
class EstrategiaDeBuscaTest {

    private static final Usuario AUTOR = new Usuario(
            "Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", "Senha@123", Papel.PUBLICADOR);
    private static final Publicacao PALESTRA = new Publicacao(AUTOR, new DadosDaPublicacao(
            "Introdução a Rust", "Inscrição aberta no laboratório.", Categoria.PALESTRA,
            LocalDateTime.of(2026, 12, 10, 14, 0), "Auditório"));

    @Test
    void palavra_chave_deve_ignorar_maiusculas_e_acentos() {
        assertTrue(new BuscaPorPalavraChave("RUST").atende(PALESTRA));
        assertTrue(new BuscaPorPalavraChave("inscricao").atende(PALESTRA));
        assertTrue(new BuscaPorPalavraChave("  laboratório ").atende(PALESTRA));
        assertFalse(new BuscaPorPalavraChave("python").atende(PALESTRA));
    }

    @Test
    void palavra_chave_em_branco_deve_ser_recusada() {
        IllegalArgumentException erro =
                assertThrows(IllegalArgumentException.class, () -> new BuscaPorPalavraChave("  "));
        assertEquals("A palavra-chave da busca é obrigatória.", erro.getMessage());
    }

    @Test
    void categoria_deve_comparar_a_categoria_da_publicacao() {
        assertTrue(new BuscaPorCategoria(Categoria.PALESTRA).atende(PALESTRA));
        assertFalse(new BuscaPorCategoria(Categoria.EVENTO).atende(PALESTRA));
        assertThrows(NullPointerException.class, () -> new BuscaPorCategoria(null));
    }

    @Test
    void autor_deve_comparar_o_login_completo_sem_diferenciar_maiusculas() {
        assertTrue(new BuscaPorAutor("Coordenacao").atende(PALESTRA));
        assertFalse(new BuscaPorAutor("coord").atende(PALESTRA));
        assertThrows(IllegalArgumentException.class, () -> new BuscaPorAutor(""));
    }

    @Test
    void descricoes_dos_criterios() {
        assertEquals("palavra-chave \"rust\"", new BuscaPorPalavraChave(" rust ").getDescricao());
        assertEquals("categoria Palestra", new BuscaPorCategoria(Categoria.PALESTRA).getDescricao());
        assertEquals("autor coordenacao", new BuscaPorAutor("coordenacao").getDescricao());
    }
}
