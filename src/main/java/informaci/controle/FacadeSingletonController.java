package informaci.controle;

import informaci.entidade.DadosDaPublicacao;
import informaci.entidade.DadosDoUsuario;
import informaci.entidade.MudancaDeSituacaoInvalidaException;
import informaci.entidade.Papel;
import informaci.entidade.Publicacao;
import informaci.entidade.RegistroDeAuditoria;
import informaci.entidade.Usuario;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Fachada única da camada de negócio (padrões Facade e Singleton).
 *
 * <p><strong>Facade:</strong> a fronteira conversa só com esta classe, que
 * delega aos gerentes de cada caso de uso ({@link GerenciadorDeUsuarios} e
 * {@link GerenciadorDePublicacoes}) e combina os dois quando uma operação
 * envolve mais de uma entidade, como publicar em nome de um usuário.
 *
 * <p><strong>Singleton:</strong> existe uma única instância, para que todas as
 * telas enxerguem os mesmos gerentes e os mesmos dados. Como o armazenamento
 * só é conhecido depois que o usuário o escolhe, a instância é criada uma vez
 * por {@link #inicializar} e obtida depois por {@link #getInstancia()}.
 *
 * <p><strong>Ordem de uso:</strong>
 * <ol>
 *   <li>o ponto de entrada escolhe o armazenamento e obtém a
 *       {@link FabricaDeRepositorios} correspondente;</li>
 *   <li>chama {@link #inicializar(FabricaDeRepositorios, ServicoDeLog)} uma
 *       única vez, com a fábrica e o serviço de log ({@link NullLog} quando
 *       não se quer registro, como nos testes);</li>
 *   <li>as telas obtêm a mesma instância por {@link #getInstancia()};</li>
 *   <li>{@link #encerrar()} descarta a instância ao fim da execução (e ao
 *       fim de cada teste), permitindo uma nova inicialização.</li>
 * </ol>
 *
 * <p><strong>Observer:</strong> cada comando, ao concluir, avisa o
 * {@link NotificadorDeOperacoes}, que repassa o aviso aos observadores
 * inscritos aqui: o {@link GerenciadorDeAcessos} (RF12) e o
 * {@link GerenciadorDeAuditoria} (RF15).
 *
 * <p><strong>State:</strong> {@link #bloquearUsuario} e
 * {@link #desbloquearUsuario} mudam a situação do usuário (ativo ou
 * bloqueado); as regras de cada situação ficam nas classes de
 * {@link informaci.entidade.SituacaoDoUsuario}, não aqui.
 *
 * <p><strong>Strategy:</strong> {@link #buscarPublicacoes} recebe o critério
 * de busca como uma {@link EstrategiaDeBusca}, escolhida pela tela.
 *
 * <p>Recebe também um {@link ServicoDeLog} e o repassa aos gerentes. A
 * biblioteca de log concreta fica isolada atrás desse contrato (padrão
 * Adapter, ADR-0004) e só é conhecida pelo ponto de entrada.
 */
public final class FacadeSingletonController {

    private static FacadeSingletonController instancia;

    private final GerenciadorDeUsuarios usuarios;
    private final GerenciadorDePublicacoes publicacoes;
    private final GerenciadorDeAcessos acessos;
    private final GerenciadorDeAuditoria auditoria;
    private final NotificadorDeOperacoes notificador;
    private final InvocadorDeComandos invocador = new InvocadorDeComandos();
    private final HistoricoDeEdicaoDePublicacao historicoDeEdicao = new HistoricoDeEdicaoDePublicacao();

    private FacadeSingletonController(
            UsuarioRepositorio usuarios, PublicacaoRepositorio publicacoes,
            RegistroDeAcessoRepositorio acessos, AuditoriaRepositorio auditoria, ServicoDeLog log) {
        this.usuarios = new GerenciadorDeUsuarios(usuarios, log);
        this.publicacoes = new GerenciadorDePublicacoes(publicacoes, log);
        this.acessos = new GerenciadorDeAcessos(acessos, log, Clock.systemDefaultZone());
        this.auditoria = new GerenciadorDeAuditoria(auditoria, log, Clock.systemDefaultZone());
        // Observer: os comandos avisam o notificador, e ele avisa os interessados.
        this.notificador = new NotificadorDeOperacoes(log);
        notificador.inscrever(this.acessos);
        notificador.inscrever(this.auditoria);
    }

    /**
     * Cria a instância única pedindo à fábrica os repositórios de todas as
     * entidades (Abstract Factory). É a única forma de criar a fachada. A
     * fachada não sabe se os repositórios guardam os dados em memória ou em
     * arquivo, só que vêm da mesma família.
     *
     * <p>Se a fábrica falhar ao criar um repositório (por exemplo, um arquivo
     * ilegível), a exceção é propagada e a fachada continua não inicializada,
     * podendo ser inicializada de novo com outra fábrica.
     *
     * <p>A verificação de "já inicializada" vem antes de pedir os repositórios,
     * para que uma segunda inicialização não leia arquivos à toa.
     *
     * @param log serviço de log repassado aos gerentes (padrão Adapter)
     * @throws IllegalStateException se a fachada já tiver sido inicializada
     */
    public static synchronized FacadeSingletonController inicializar(
            FabricaDeRepositorios fabrica, ServicoDeLog log) {
        Objects.requireNonNull(fabrica, "A fábrica de repositórios é obrigatória.");
        Objects.requireNonNull(log, "O serviço de log é obrigatório.");
        exigirNaoInicializada();
        return criarInstancia(fabrica.criarRepositorioDeUsuarios(), fabrica.criarRepositorioDePublicacoes(),
                fabrica.criarRepositorioDeAcessos(), fabrica.criarRepositorioDeAuditoria(), log);
    }

    private static void exigirNaoInicializada() {
        if (instancia != null) {
            throw new IllegalStateException("A fachada já foi inicializada.");
        }
    }

    private static FacadeSingletonController criarInstancia(
            UsuarioRepositorio usuarios, PublicacaoRepositorio publicacoes,
            RegistroDeAcessoRepositorio acessos, AuditoriaRepositorio auditoria, ServicoDeLog log) {
        instancia = new FacadeSingletonController(
                Objects.requireNonNull(usuarios, "O repositório de usuários é obrigatório."),
                Objects.requireNonNull(publicacoes, "O repositório de publicações é obrigatório."),
                Objects.requireNonNull(acessos, "O repositório de acessos é obrigatório."),
                Objects.requireNonNull(auditoria, "O repositório da auditoria é obrigatório."),
                log);
        return instancia;
    }

    /**
     * @throws IllegalStateException se a fachada ainda não tiver sido inicializada
     */
    public static synchronized FacadeSingletonController getInstancia() {
        if (instancia == null) {
            throw new IllegalStateException("A fachada ainda não foi inicializada.");
        }
        return instancia;
    }

    /**
     * Descarta a instância única. Usado ao encerrar a aplicação e pelos testes,
     * para que cada um comece com uma fachada nova.
     */
    public static synchronized void encerrar() {
        instancia = null;
    }

    // ---- Usuários ----

    /** @see GerenciadorDeUsuarios#adicionar */
    public Usuario adicionarUsuario(String nome, String email, String login, String senha, Papel papel) {
        return invocador.executar(
                new AdicionarUsuarioComando(usuarios, notificador, nome, email, login, senha, papel));
    }

    public List<Usuario> listarUsuarios() {
        return invocador.executar(new ListarUsuariosComando(usuarios, notificador));
    }

    /**
     * Edita o usuário e atualiza o autor nas publicações dele, para que o feed
     * mostre os dados novos.
     *
     * @see GerenciadorDeUsuarios#editar
     */
    public Usuario editarUsuario(UUID id, DadosDoUsuario novosDados) {
        return invocador.executar(new EditarUsuarioComando(usuarios, publicacoes, notificador, id, novosDados));
    }

    /**
     * Remove o usuário, desde que ele não seja autor de nenhuma publicação.
     *
     * @throws UsuarioComPublicacoesException se o usuário tiver publicações
     * @throws UsuarioNaoEncontradoException  se não houver usuário com essa identidade
     */
    public void removerUsuario(UUID id) {
        invocador.executar(new RemoverUsuarioComando(usuarios, publicacoes, notificador, id));
    }

    /**
     * Bloqueia o usuário, que deixa de poder publicar (UC10). O que pode ou
     * não ser feito em cada situação fica nas classes de situação (padrão
     * State).
     *
     * @throws UsuarioNaoEncontradoException      se não houver usuário com essa identidade
     * @throws MudancaDeSituacaoInvalidaException se o usuário já estiver bloqueado
     */
    public Usuario bloquearUsuario(UUID id) {
        return invocador.executar(new BloquearUsuarioComando(usuarios, notificador, id));
    }

    /**
     * Desbloqueia o usuário, que volta a ser ativo (UC10).
     *
     * @throws UsuarioNaoEncontradoException      se não houver usuário com essa identidade
     * @throws MudancaDeSituacaoInvalidaException se o usuário já estiver ativo
     */
    public Usuario desbloquearUsuario(UUID id) {
        return invocador.executar(new DesbloquearUsuarioComando(usuarios, notificador, id));
    }

    // ---- Publicações ----

    /**
     * Publica em nome do usuário com o e-mail informado.
     *
     * @throws UsuarioNaoEncontradoException se nenhum usuário tiver esse e-mail
     * @see GerenciadorDePublicacoes#publicar
     */
    public Publicacao publicar(String emailDoAutor, DadosDaPublicacao dados) {
        return invocador.executar(new PublicarComando(usuarios, publicacoes, notificador, emailDoAutor, dados));
    }

    public List<Publicacao> listarFeed() {
        return invocador.executar(new ListarFeedComando(publicacoes, notificador));
    }

    /**
     * Publicações do feed que atendem ao critério escolhido, na ordem do feed
     * (UC18). O critério é uma estratégia ({@link BuscaPorPalavraChave},
     * {@link BuscaPorCategoria} ou {@link BuscaPorAutor}, padrão Strategy).
     */
    public List<Publicacao> buscarPublicacoes(EstrategiaDeBusca estrategia) {
        return invocador.executar(new BuscarPublicacoesComando(publicacoes, notificador, estrategia));
    }

    /**
     * Edita a publicação e guarda o estado anterior, para que esta edição
     * possa ser desfeita (padrão Memento).
     *
     * @see GerenciadorDePublicacoes#editar
     */
    public Publicacao editarPublicacao(UUID id, DadosDaPublicacao novosDados) {
        return invocador.executar(
                new EditarPublicacaoComando(publicacoes, notificador, historicoDeEdicao, id, novosDados));
    }

    /**
     * Desfaz a última edição de publicação, devolvendo a publicação ao estado
     * de antes dela (padrão Memento). Só a última edição pode ser desfeita, e
     * uma única vez.
     *
     * @return a publicação como estava antes da última edição
     * @throws NadaParaDesfazerException       se não houver edição para desfazer
     * @throws PublicacaoNaoEncontradaException se a publicação não existir mais
     */
    public Publicacao desfazerUltimaEdicaoDePublicacao() {
        return invocador.executar(new DesfazerEdicaoDePublicacaoComando(publicacoes, notificador, historicoDeEdicao));
    }

    /** @see GerenciadorDePublicacoes#remover */
    public void removerPublicacao(UUID id) {
        invocador.executar(new RemoverPublicacaoComando(publicacoes, notificador, historicoDeEdicao, id));
    }

    // ---- Relatório de acessos ----

    /**
     * Gera o relatório de estatísticas de acesso no formato escolhido (RF13),
     * usando a subclasse do Template Method correspondente ao formato.
     *
     * @return o conteúdo do arquivo do relatório
     */
    public byte[] gerarRelatorioDeAcessos(FormatoDeRelatorio formato) {
        return invocador.executar(new GerarRelatorioDeAcessosComando(acessos, formato));
    }

    // ---- Auditoria ----

    /**
     * Ações que alteraram dados, da mais antiga para a mais recente (RF15).
     * Os registros são feitos pelo {@link GerenciadorDeAuditoria}, avisado a
     * cada operação concluída (padrão Observer).
     */
    public List<RegistroDeAuditoria> listarAuditoria() {
        return invocador.executar(new ListarAuditoriaComando(auditoria));
    }

    // ---- Estatísticas ----

    public int quantidadeDeUsuarios() {
        return invocador.executar(new QuantidadeDeUsuariosComando(usuarios));
    }

    public int quantidadeDePublicacoes() {
        return invocador.executar(new QuantidadeDePublicacoesComando(publicacoes));
    }

    /** Total de entidades cadastradas no sistema: usuários mais publicações. */
    public int quantidadeDeEntidadesCadastradas() {
        return invocador.executar(new QuantidadeDeEntidadesCadastradasComando(usuarios, publicacoes));
    }
}
