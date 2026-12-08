package informaci.controle;

import informaci.entidade.RegistroDeAuditoria;

import java.util.List;

/** Comando que lista as ações registradas na auditoria (RF15). */
final class ListarAuditoriaComando implements Comando<List<RegistroDeAuditoria>> {

    private final GerenciadorDeAuditoria auditoria;

    ListarAuditoriaComando(GerenciadorDeAuditoria auditoria) {
        this.auditoria = auditoria;
    }

    @Override
    public List<RegistroDeAuditoria> executar() {
        return auditoria.listarRegistros();
    }
}
