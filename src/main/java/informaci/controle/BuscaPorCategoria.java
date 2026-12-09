package informaci.controle;

import informaci.entidade.Categoria;
import informaci.entidade.Publicacao;

import java.util.Objects;

/** Busca as publicações de uma categoria: notícia, evento, palestra ou comunicado. */
public final class BuscaPorCategoria implements EstrategiaDeBusca {

    private final Categoria categoria;

    public BuscaPorCategoria(Categoria categoria) {
        this.categoria = Objects.requireNonNull(categoria, "A categoria da busca é obrigatória.");
    }

    @Override
    public boolean atende(Publicacao publicacao) {
        return publicacao.getCategoria() == categoria;
    }

    @Override
    public String getDescricao() {
        return "categoria " + categoria.getNome();
    }
}
