package informaci.persistencia;

import informaci.controle.AuditoriaRepositorio;
import informaci.entidade.RegistroDeAuditoria;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Guarda a auditoria num arquivo binário, como os demais repositórios em
 * arquivo: lê no construtor, regrava a cada registro e, se a gravação falhar,
 * desfaz o registro em memória.
 */
public class AuditoriaRepositorioEmArquivo implements AuditoriaRepositorio {

    private final Path arquivo;
    private final List<RegistroDeAuditoria> registros = new ArrayList<>();

    /**
     * @throws PersistenciaException se o arquivo existir mas não puder ser lido
     */
    public AuditoriaRepositorioEmArquivo(Path arquivo) {
        this.arquivo = Objects.requireNonNull(arquivo, "O caminho do arquivo é obrigatório.");
        try {
            registros.addAll(ArquivoBinario.ler(arquivo, RegistroDeAuditoria.class));
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("Não foi possível ler a auditoria de " + arquivo + ".", e);
        }
    }

    @Override
    public void salvar(RegistroDeAuditoria registro) {
        registros.add(Objects.requireNonNull(registro, "Não é possível salvar um registro de auditoria nulo."));
        try {
            ArquivoBinario.gravar(arquivo, List.copyOf(registros));
        } catch (IOException e) {
            registros.remove(registros.size() - 1);
            throw new PersistenciaException("Não foi possível gravar a auditoria em " + arquivo + ".", e);
        }
    }

    @Override
    public List<RegistroDeAuditoria> listarTodos() {
        return List.copyOf(registros);
    }
}
