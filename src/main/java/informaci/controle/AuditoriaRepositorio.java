package informaci.controle;

import informaci.entidade.RegistroDeAuditoria;

import java.util.List;

/**
 * Contrato de armazenamento da auditoria (padrão Repository).
 *
 * <p>Fica no controle, como os demais repositórios (ADR-0001, ADR-0003), e é
 * criado pela mesma {@link FabricaDeRepositorios} das outras entidades.
 */
public interface AuditoriaRepositorio {

    /**
     * Acrescenta o registro ao final.
     *
     * @throws NullPointerException se o registro for nulo
     */
    void salvar(RegistroDeAuditoria registro);

    /** Todos os registros, na ordem em que foram salvos. */
    List<RegistroDeAuditoria> listarTodos();
}
