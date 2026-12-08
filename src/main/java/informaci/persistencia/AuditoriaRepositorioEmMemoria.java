package informaci.persistencia;

import informaci.controle.AuditoriaRepositorio;
import informaci.entidade.RegistroDeAuditoria;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Guarda a auditoria em memória RAM; os registros se perdem ao encerrar.
 */
public class AuditoriaRepositorioEmMemoria implements AuditoriaRepositorio {

    private final List<RegistroDeAuditoria> registros = new ArrayList<>();

    @Override
    public void salvar(RegistroDeAuditoria registro) {
        registros.add(Objects.requireNonNull(registro, "Não é possível salvar um registro de auditoria nulo."));
    }

    @Override
    public List<RegistroDeAuditoria> listarTodos() {
        return List.copyOf(registros);
    }
}
