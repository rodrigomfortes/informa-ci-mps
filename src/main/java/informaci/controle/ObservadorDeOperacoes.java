package informaci.controle;

/**
 * Observador do padrão <strong>Observer</strong>: é avisado a cada operação
 * concluída pela camada de negócio.
 *
 * <p>Hoje há dois observadores: o {@link GerenciadorDeAcessos}, que registra o
 * acesso (RF12), e o {@link GerenciadorDeAuditoria}, que registra as ações que
 * alteram dados (RF15). Um novo interessado (por exemplo, um aviso por e-mail)
 * é só mais uma implementação inscrita no {@link NotificadorDeOperacoes}.
 */
public interface ObservadorDeOperacoes {

    /**
     * Chamado depois que a operação foi concluída. Uma falha aqui não desfaz a
     * operação nem impede que os outros observadores sejam avisados.
     */
    void operacaoConcluida(EventoDeOperacao evento);
}
