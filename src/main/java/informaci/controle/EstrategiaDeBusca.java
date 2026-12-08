package informaci.controle;

import informaci.entidade.Publicacao;

/**
 * Critério para buscar publicações no feed (padrão Strategy, UC18).
 *
 * <p>O {@link GerenciadorDePublicacoes} é o contexto: percorre o feed e
 * pergunta à estratégia recebida se cada publicação atende à busca. Cada
 * critério ({@link BuscaPorPalavraChave}, {@link BuscaPorCategoria} e
 * {@link BuscaPorAutor}) é uma classe própria, e um critério novo não muda o
 * gerenciador, a fachada nem os critérios que já existem.
 */
public interface EstrategiaDeBusca {

    /** Se a publicação atende a este critério. */
    boolean atende(Publicacao publicacao);

    /** O critério e o valor buscado, como aparecem nas telas, por exemplo {@code categoria Palestra}. */
    String getDescricao();
}
