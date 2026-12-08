package informaci.controle;

import informaci.entidade.Publicacao;

/**
 * Busca as publicações de um autor pelo login, sem diferenciar maiúsculas de
 * minúsculas. O login precisa ser o completo, não um pedaço dele.
 */
public final class BuscaPorAutor implements EstrategiaDeBusca {

    private final String login;

    /**
     * @throws IllegalArgumentException se o login estiver em branco
     */
    public BuscaPorAutor(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("O login do autor da busca é obrigatório.");
        }
        this.login = login.strip();
    }

    @Override
    public boolean atende(Publicacao publicacao) {
        return publicacao.getAutor().getLogin().equalsIgnoreCase(login);
    }

    @Override
    public String getDescricao() {
        return "autor " + login;
    }
}
