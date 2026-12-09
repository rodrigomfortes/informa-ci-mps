package informaci.entidade;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Usuário cadastrado no sistema.
 *
 * <p>Nenhum usuário existe em estado inválido: o construtor passa cada dado
 * pelo seu validador ({@link ValidadorDeNome}, {@link ValidadorDeEmail},
 * {@link ValidadorDeLogin} e {@link ValidadorDeSenha}), de modo que qualquer
 * instância que chegue às demais camadas já está consistente. As regras ficam
 * nos validadores para poderem ser reaproveitadas e testadas isoladamente.
 *
 * <p>É também o contexto do padrão State: guarda a {@link SituacaoDoUsuario}
 * (ativo ou bloqueado) e repassa a ela o bloqueio, o desbloqueio e a pergunta
 * "pode publicar?" (UC10). Como o usuário é imutável, bloquear ou desbloquear
 * devolve uma nova instância com a mesma identidade e a nova situação.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String nome;
    private final String email;
    private final String login;
    private final String senha;
    private final Papel papel;
    /**
     * Nulo só em usuários gravados antes do bloqueio existir; esses são lidos
     * como ativos (ver {@link #getSituacao()}).
     */
    private final SituacaoDoUsuario situacao;

    /**
     * @throws NomeInvalidoException  se o nome estiver em branco
     * @throws EmailInvalidoException se o e-mail estiver vazio ou em formato inválido
     * @throws LoginInvalidoException se o login violar alguma regra de formato
     * @throws SenhaInvalidaException se a senha não atender à política de senhas
     */
    public Usuario(String nome, String email, String login, String senha, Papel papel) {
        this(UUID.randomUUID(), nome, email, login, senha, papel, SituacaoAtiva.INSTANCIA);
    }

    private Usuario(UUID id, String nome, String email, String login, String senha, Papel papel,
            SituacaoDoUsuario situacao) {
        this.id = id;
        this.nome = ValidadorDeNome.validar(nome);
        this.email = ValidadorDeEmail.validar(email);
        this.login = ValidadorDeLogin.validar(login);
        this.senha = ValidadorDeSenha.validar(senha, this.login, this.email);
        this.papel = Objects.requireNonNull(papel, "O papel do usuário é obrigatório.");
        this.situacao = Objects.requireNonNull(situacao, "A situação do usuário é obrigatória.");
    }

    /**
     * Devolve este usuário bloqueado. Quem decide se o bloqueio é possível é
     * a situação atual (padrão State).
     *
     * @throws MudancaDeSituacaoInvalidaException se o usuário já estiver bloqueado
     */
    public Usuario bloquear() {
        return comSituacao(getSituacao().bloquear());
    }

    /**
     * Devolve este usuário ativo de novo.
     *
     * @throws MudancaDeSituacaoInvalidaException se o usuário já estiver ativo
     */
    public Usuario desbloquear() {
        return comSituacao(getSituacao().desbloquear());
    }

    /** Se a situação atual permite publicar; o papel Publicador é exigido à parte. */
    public boolean podePublicar() {
        return getSituacao().podePublicar();
    }

    private Usuario comSituacao(SituacaoDoUsuario novaSituacao) {
        return new Usuario(id, nome, email, login, senha, papel, novaSituacao);
    }

    /**
     * Devolve a versão editada deste usuário: mesma identidade, com os novos
     * dados, todos validados de novo, e a mesma situação.
     *
     * @throws IllegalArgumentException (ou uma subclasse específica) se algum dado for inválido
     */
    public Usuario comDados(DadosDoUsuario novosDados) {
        Objects.requireNonNull(novosDados, "Os dados do usuário são obrigatórios.");
        return new Usuario(id, novosDados.nome(), novosDados.email(), novosDados.login(),
                novosDados.senha(), novosDados.papel(), getSituacao());
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }

    public Papel getPapel() {
        return papel;
    }

    /** Situação atual; usuários gravados antes do bloqueio existir são ativos. */
    public SituacaoDoUsuario getSituacao() {
        return situacao == null ? SituacaoAtiva.INSTANCIA : situacao;
    }

    /**
     * Dois usuários são o mesmo quando possuem a mesma identidade, ainda que
     * seus demais atributos venham a divergir.
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Usuario usuario)) {
            return false;
        }
        return id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** A senha fica de fora de propósito, para não vazar em logs e mensagens. */
    @Override
    public String toString() {
        return "Usuario{id=%s, nome='%s', email='%s', login='%s', papel=%s, situacao=%s}"
                .formatted(id, nome, email, login, papel, getSituacao());
    }
}
