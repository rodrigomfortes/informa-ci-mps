package informaci.entidade;

/**
 * Operação do sistema que conta como um acesso (RF12).
 *
 * <p>As operações que alteram dados (cadastrar, editar, remover, publicar,
 * desfazer, bloquear e desbloquear) também entram na auditoria (RF15); as
 * consultas não.
 */
public enum TipoDeOperacao {

    CADASTRO_DE_USUARIO("Cadastro de usuário", true),
    LISTAGEM_DE_USUARIOS("Listagem de usuários", false),
    EDICAO_DE_USUARIO("Edição de usuário", true),
    REMOCAO_DE_USUARIO("Remoção de usuário", true),
    PUBLICACAO("Publicação", true),
    CONSULTA_AO_FEED("Consulta ao feed", false),
    EDICAO_DE_PUBLICACAO("Edição de publicação", true),
    REMOCAO_DE_PUBLICACAO("Remoção de publicação", true),
    DESFAZER_EDICAO_DE_PUBLICACAO("Desfazer edição de publicação", true),
    BLOQUEIO_DE_USUARIO("Bloqueio de usuário", true),
    DESBLOQUEIO_DE_USUARIO("Desbloqueio de usuário", true),
    BUSCA_DE_PUBLICACOES("Busca de publicações", false);

    private final String descricao;
    private final boolean alteraDados;

    TipoDeOperacao(String descricao, boolean alteraDados) {
        this.descricao = descricao;
        this.alteraDados = alteraDados;
    }

    /** Nome da operação como aparece nos relatórios. */
    public String getDescricao() {
        return descricao;
    }

    /** Se a operação cria, altera ou remove dados (e por isso entra na auditoria). */
    public boolean alteraDados() {
        return alteraDados;
    }
}
