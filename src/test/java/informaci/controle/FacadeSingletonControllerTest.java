package informaci.controle;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.charset.StandardCharsets;
import informaci.entidade.Usuario;
import informaci.entidade.DadosDoUsuario;
import informaci.entidade.Categoria;
import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.Papel;
import informaci.entidade.Publicacao;
import informaci.entidade.PublicacaoInvalidaException;
import informaci.persistencia.AuditoriaRepositorioEmMemoria;
import informaci.persistencia.FabricaDeRepositoriosEmMemoria;
import informaci.persistencia.PersistenciaException;
import informaci.persistencia.PublicacaoRepositorioEmMemoria;
import informaci.persistencia.RegistroDeAcessoRepositorioEmMemoria;
import informaci.persistencia.UsuarioRepositorioEmMemoria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FacadeSingletonControllerTest {

    private static final String SENHA = "Senha@123";
    private static final DadosDaPublicacao COMUNICADO =
            new DadosDaPublicacao("Mudança de sala", "Aula na sala 101.", Categoria.COMUNICADO, null, null);

    private FacadeSingletonController fachada;

    @BeforeEach
    void inicializarFachada() {
        fachada = FacadeSingletonController.inicializar(new FabricaDeRepositoriosEmMemoria(), new NullLog());
    }

    @AfterEach
    void encerrarFachada() {
        FacadeSingletonController.encerrar();
    }

    @Test
    void deve_devolver_sempre_a_mesma_instancia() {
        assertSame(fachada, FacadeSingletonController.getInstancia());
        assertSame(FacadeSingletonController.getInstancia(), FacadeSingletonController.getInstancia());
    }

    @Test
    void deve_recusar_uma_segunda_inicializacao() {
        assertThrows(IllegalStateException.class, () -> FacadeSingletonController.inicializar(
                new FabricaDeRepositoriosEmMemoria(), new NullLog()));
    }

    @Test
    void deve_recusar_obter_a_instancia_antes_de_inicializar() {
        FacadeSingletonController.encerrar();

        assertThrows(IllegalStateException.class, FacadeSingletonController::getInstancia);
    }

    @Test
    void deve_recusar_repositorio_nulo() {
        FacadeSingletonController.encerrar();

        FabricaDeRepositorios fabricaSemUsuarios = new FabricaDeRepositoriosEmMemoria() {
            @Override
            public UsuarioRepositorio criarRepositorioDeUsuarios() {
                return null;
            }
        };

        assertThrows(NullPointerException.class,
                () -> FacadeSingletonController.inicializar(fabricaSemUsuarios, new NullLog()));
        assertThrows(IllegalStateException.class, FacadeSingletonController::getInstancia);
    }

    @Test
    void deve_recusar_log_nulo() {
        FacadeSingletonController.encerrar();

        assertThrows(NullPointerException.class,
                () -> FacadeSingletonController.inicializar(new FabricaDeRepositoriosEmMemoria(), null));
        assertThrows(IllegalStateException.class, FacadeSingletonController::getInstancia);
    }

    @Test
    void deve_inicializar_com_os_repositorios_criados_pela_fabrica() {
        FacadeSingletonController.encerrar();
        FabricaDeRepositorios fabrica = new FabricaDeRepositorios() {
            @Override
            public UsuarioRepositorio criarRepositorioDeUsuarios() {
                return new UsuarioRepositorioEmMemoria();
            }

            @Override
            public PublicacaoRepositorio criarRepositorioDePublicacoes() {
                return new PublicacaoRepositorioEmMemoria();
            }

            @Override
            public RegistroDeAcessoRepositorio criarRepositorioDeAcessos() {
                return new RegistroDeAcessoRepositorioEmMemoria();
            }

            @Override
            public AuditoriaRepositorio criarRepositorioDeAuditoria() {
                return new AuditoriaRepositorioEmMemoria();
            }
        };

        FacadeSingletonController criada = FacadeSingletonController.inicializar(fabrica, new NullLog());
        criada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        criada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);

        assertSame(criada, FacadeSingletonController.getInstancia());
        assertEquals(2, criada.quantidadeDeEntidadesCadastradas());
    }

    @Test
    void deve_recusar_fabrica_nula() {
        FacadeSingletonController.encerrar();

        assertThrows(NullPointerException.class,
                () -> FacadeSingletonController.inicializar(null, new NullLog()));
    }

    @Test
    void deve_continuar_nao_inicializada_quando_a_fabrica_falha_ao_criar_os_usuarios() {
        FacadeSingletonController.encerrar();
        PersistenciaException falha = new PersistenciaException("usuários ilegíveis", null);

        assertSame(falha, assertThrows(PersistenciaException.class,
                () -> FacadeSingletonController.inicializar(fabricaQueFalha(falha, null), new NullLog())));
        assertThrows(IllegalStateException.class, FacadeSingletonController::getInstancia);
    }

    @Test
    void deve_continuar_nao_inicializada_quando_a_fabrica_falha_ao_criar_as_publicacoes() {
        FacadeSingletonController.encerrar();
        PersistenciaException falha = new PersistenciaException("publicações ilegíveis", null);

        assertSame(falha, assertThrows(PersistenciaException.class,
                () -> FacadeSingletonController.inicializar(fabricaQueFalha(null, falha), new NullLog())));
        assertThrows(IllegalStateException.class, FacadeSingletonController::getInstancia);
    }

    @Test
    void deve_aceitar_outra_fabrica_depois_de_uma_falha() {
        FacadeSingletonController.encerrar();
        PersistenciaException falha = new PersistenciaException("usuários ilegíveis", null);
        assertThrows(PersistenciaException.class,
                () -> FacadeSingletonController.inicializar(fabricaQueFalha(falha, null), new NullLog()));

        FacadeSingletonController criada = FacadeSingletonController.inicializar(fabricaQueFalha(null, null), new NullLog());

        assertSame(criada, FacadeSingletonController.getInstancia());
    }

    @Test
    void nao_deve_pedir_repositorios_a_fabrica_quando_ja_inicializada() {
        PersistenciaException naoDeveriaSerLancada = new PersistenciaException("não deveria ler", null);

        assertThrows(IllegalStateException.class, () -> FacadeSingletonController.inicializar(
                fabricaQueFalha(naoDeveriaSerLancada, naoDeveriaSerLancada), new NullLog()));
    }

    /** Fábrica em memória que lança a falha indicada (se não for nula) ao criar cada repositório. */
    private static FabricaDeRepositorios fabricaQueFalha(
            PersistenciaException falhaDeUsuarios, PersistenciaException falhaDePublicacoes) {
        return new FabricaDeRepositorios() {
            @Override
            public UsuarioRepositorio criarRepositorioDeUsuarios() {
                if (falhaDeUsuarios != null) {
                    throw falhaDeUsuarios;
                }
                return new UsuarioRepositorioEmMemoria();
            }

            @Override
            public PublicacaoRepositorio criarRepositorioDePublicacoes() {
                if (falhaDePublicacoes != null) {
                    throw falhaDePublicacoes;
                }
                return new PublicacaoRepositorioEmMemoria();
            }

            @Override
            public RegistroDeAcessoRepositorio criarRepositorioDeAcessos() {
                return new RegistroDeAcessoRepositorioEmMemoria();
            }

            @Override
            public AuditoriaRepositorio criarRepositorioDeAuditoria() {
                return new AuditoriaRepositorioEmMemoria();
            }
        };
    }

    @Test
    void deve_publicar_em_nome_do_usuario_com_o_email_informado() {
        fachada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);

        Publicacao publicacao = fachada.publicar("  COORDENACAO@ci.ufpb.br ", COMUNICADO);

        assertEquals("coordenacao", publicacao.getAutor().getLogin());
        assertEquals(1, fachada.listarFeed().size());
    }

    @Test
    void deve_recusar_publicar_com_email_nao_cadastrado() {
        assertThrows(UsuarioNaoEncontradoException.class,
                () -> fachada.publicar("ninguem@ci.ufpb.br", COMUNICADO));
    }

    @Test
    void deve_recusar_publicar_por_usuario_que_nao_e_publicador() {
        fachada.adicionarUsuario("Ana Souza", "ana@academico.ufpb.br", "anasouza", SENHA, Papel.MEMBRO);

        assertThrows(PublicacaoInvalidaException.class, () -> fachada.publicar("ana@academico.ufpb.br", COMUNICADO));
        assertEquals(0, fachada.quantidadeDePublicacoes());
    }

    @Test
    void deve_contar_todas_as_entidades_cadastradas() {
        fachada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        fachada.adicionarUsuario("Ana Souza", "ana@academico.ufpb.br", "anasouza", SENHA, Papel.MEMBRO);
        fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);

        assertEquals(2, fachada.quantidadeDeUsuarios());
        assertEquals(1, fachada.quantidadeDePublicacoes());
        assertEquals(3, fachada.quantidadeDeEntidadesCadastradas());
    }

    @Test
    void deve_contar_zero_entidades_quando_nada_foi_cadastrado() {
        assertEquals(0, fachada.quantidadeDeEntidadesCadastradas());
    }

    @Test
    void deve_editar_e_remover_publicacoes() {
        fachada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        Publicacao publicacao = fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);

        fachada.editarPublicacao(publicacao.getId(),
                new DadosDaPublicacao("Sala alterada", "Aula na sala 102.", Categoria.COMUNICADO, null, null));
        assertEquals("Sala alterada", fachada.listarFeed().get(0).getTitulo());

        fachada.removerPublicacao(publicacao.getId());
        assertEquals(0, fachada.quantidadeDePublicacoes());
    }

    @Test
    void deve_recusar_remover_usuario_que_tem_publicacoes() {
        Usuario autor = fachada.adicionarUsuario(
                "Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);

        assertThrows(UsuarioComPublicacoesException.class, () -> fachada.removerUsuario(autor.getId()));
        assertEquals(1, fachada.quantidadeDeUsuarios());
    }

    @Test
    void deve_remover_usuario_sem_publicacoes() {
        Usuario ana = fachada.adicionarUsuario("Ana Souza", "ana@academico.ufpb.br", "anasouza", SENHA, Papel.MEMBRO);

        fachada.removerUsuario(ana.getId());

        assertEquals(0, fachada.quantidadeDeEntidadesCadastradas());
    }

    @Test
    void deve_mostrar_os_dados_novos_do_autor_no_feed_depois_de_editar() {
        Usuario autor = fachada.adicionarUsuario(
                "Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);

        fachada.editarUsuario(autor.getId(), new DadosDoUsuario(
                "Coordenação de Computação", "coordenacao@ci.ufpb.br", "coordcc", SENHA, Papel.PUBLICADOR));

        assertEquals("coordcc", fachada.listarFeed().get(0).getAutor().getLogin());
    }

    private String relatorioHtml() {
        return new String(fachada.gerarRelatorioDeAcessos(FormatoDeRelatorio.HTML), StandardCharsets.UTF_8);
    }

    @Test
    void deve_registrar_um_acesso_por_operacao_concluida() {
        fachada.adicionarUsuario("Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);
        fachada.listarFeed();

        String relatorio = relatorioHtml();

        assertTrue(relatorio.contains("<p>Total de acessos: 3</p>"));
        assertTrue(relatorio.contains("<tr><td>Cadastro de usuário</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>Publicação</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>Consulta ao feed</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>coordenacao</td><td>2</td></tr>"));
    }

    @Test
    void nao_deve_registrar_acesso_de_operacao_que_falhou() {
        assertThrows(UsuarioNaoEncontradoException.class,
                () -> fachada.publicar("ninguem@ci.ufpb.br", COMUNICADO));

        assertTrue(relatorioHtml().contains("<p>Total de acessos: 0</p>"));
    }

    @Test
    void deve_registrar_edicao_e_remocao_com_o_usuario_envolvido() {
        Usuario autor = fachada.adicionarUsuario(
                "Coordenação", "coordenacao@ci.ufpb.br", "coordenacao", SENHA, Papel.PUBLICADOR);
        Publicacao publicacao = fachada.publicar("coordenacao@ci.ufpb.br", COMUNICADO);
        fachada.editarPublicacao(publicacao.getId(), COMUNICADO);
        fachada.removerPublicacao(publicacao.getId());
        fachada.removerUsuario(autor.getId());

        String relatorio = relatorioHtml();

        assertTrue(relatorio.contains("<tr><td>Edição de publicação</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>Remoção de publicação</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>Remoção de usuário</td><td>1</td></tr>"));
        assertTrue(relatorio.contains("<tr><td>coordenacao</td><td>5</td></tr>"));
    }

    @Test
    void deve_gerar_o_relatorio_em_pdf() {
        byte[] pdf = fachada.gerarRelatorioDeAcessos(FormatoDeRelatorio.PDF);

        assertTrue(new String(pdf, StandardCharsets.ISO_8859_1).startsWith("%PDF-1.4"));
    }
}
