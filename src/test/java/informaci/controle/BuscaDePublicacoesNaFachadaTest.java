package informaci.controle;

import informaci.entidade.Categoria;
import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.Papel;
import informaci.entidade.Publicacao;
import informaci.persistencia.FabricaDeRepositoriosEmMemoria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Busca de publicações pela fachada, com cada estratégia (UC18, padrão Strategy). */
class BuscaDePublicacoesNaFachadaTest {

    private FacadeSingletonController fachada;

    @BeforeEach
    void publicarTresAvisos() {
        fachada = FacadeSingletonController.inicializar(new FabricaDeRepositoriosEmMemoria(), new NullLog());
        fachada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", "Senha@123", Papel.PUBLICADOR);
        fachada.adicionarUsuario("Laboratório", "lab@ci.ufpb.br", "laboratorio", "Senha@123", Papel.PUBLICADOR);
        fachada.publicar("coordenacao@ci.ufpb.br",
                new DadosDaPublicacao("Matrícula", "Prazo de matrícula.", Categoria.COMUNICADO, null, null));
        fachada.publicar("lab@ci.ufpb.br", new DadosDaPublicacao("Introdução a Rust", "Palestra sobre Rust.",
                Categoria.PALESTRA, LocalDateTime.of(2026, 12, 10, 14, 0), "Auditório"));
        fachada.publicar("coordenacao@ci.ufpb.br",
                new DadosDaPublicacao("Rust no currículo", "Nova disciplina.", Categoria.NOTICIA, null, null));
    }

    @AfterEach
    void encerrarFachada() {
        FacadeSingletonController.encerrar();
    }

    private static List<String> titulos(List<Publicacao> publicacoes) {
        return publicacoes.stream().map(Publicacao::getTitulo).toList();
    }

    @Test
    void deve_buscar_por_palavra_chave_na_ordem_do_feed() {
        assertEquals(List.of("Rust no currículo", "Introdução a Rust"),
                titulos(fachada.buscarPublicacoes(new BuscaPorPalavraChave("rust"))));
    }

    @Test
    void deve_buscar_por_categoria() {
        assertEquals(List.of("Introdução a Rust"),
                titulos(fachada.buscarPublicacoes(new BuscaPorCategoria(Categoria.PALESTRA))));
    }

    @Test
    void deve_buscar_por_autor() {
        assertEquals(List.of("Rust no currículo", "Matrícula"),
                titulos(fachada.buscarPublicacoes(new BuscaPorAutor("coordenacao"))));
    }

    @Test
    void busca_sem_resultado_devolve_lista_vazia() {
        assertTrue(fachada.buscarPublicacoes(new BuscaPorCategoria(Categoria.EVENTO)).isEmpty());
    }

    @Test
    void deve_recusar_busca_sem_criterio() {
        assertThrows(NullPointerException.class, () -> fachada.buscarPublicacoes(null));
    }

    @Test
    void busca_conta_como_acesso_mas_nao_entra_na_auditoria() {
        int auditadas = fachada.listarAuditoria().size();

        fachada.buscarPublicacoes(new BuscaPorAutor("laboratorio"));

        String relatorio = new String(fachada.gerarRelatorioDeAcessos(FormatoDeRelatorio.HTML), StandardCharsets.UTF_8);
        // 2 cadastros e 3 publicações no @BeforeEach, mais esta busca.
        assertTrue(relatorio.contains("<p>Total de acessos: 6</p>"));
        assertEquals(auditadas, fachada.listarAuditoria().size());
    }
}
