package informaci.controle;

import informaci.entidade.Publicacao;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Busca as publicações que têm a palavra-chave no título ou no texto, sem
 * diferenciar maiúsculas de minúsculas nem letras com e sem acento.
 */
public final class BuscaPorPalavraChave implements EstrategiaDeBusca {

    private final String palavraChave;
    private final String palavraChaveNormalizada;

    /**
     * @throws IllegalArgumentException se a palavra-chave estiver em branco
     */
    public BuscaPorPalavraChave(String palavraChave) {
        if (palavraChave == null || palavraChave.isBlank()) {
            throw new IllegalArgumentException("A palavra-chave da busca é obrigatória.");
        }
        this.palavraChave = palavraChave.strip();
        this.palavraChaveNormalizada = normalizar(this.palavraChave);
    }

    @Override
    public boolean atende(Publicacao publicacao) {
        return normalizar(publicacao.getTitulo()).contains(palavraChaveNormalizada)
                || normalizar(publicacao.getTexto()).contains(palavraChaveNormalizada);
    }

    @Override
    public String getDescricao() {
        return "palavra-chave \"" + palavraChave + "\"";
    }

    /** Minúsculas e sem acentos, para que "Inscrição" e "inscricao" se encontrem. */
    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
