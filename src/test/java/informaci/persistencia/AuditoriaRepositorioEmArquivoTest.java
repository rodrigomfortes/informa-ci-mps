package informaci.persistencia;

import informaci.entidade.RegistroDeAuditoria;
import informaci.entidade.TipoDeOperacao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuditoriaRepositorioEmArquivoTest {

    private static final RegistroDeAuditoria CADASTRO = new RegistroDeAuditoria(
            LocalDateTime.of(2026, 12, 6, 10, 0), TipoDeOperacao.CADASTRO_DE_USUARIO, "ana", "Papel: MEMBRO");
    private static final RegistroDeAuditoria REMOCAO = new RegistroDeAuditoria(
            LocalDateTime.of(2026, 12, 6, 10, 5), TipoDeOperacao.REMOCAO_DE_USUARIO, "ana", null);

    @TempDir
    Path pasta;

    @Test
    void deve_manter_a_auditoria_na_ordem_apos_reabrir() {
        Path arquivo = pasta.resolve("auditoria.bin");
        AuditoriaRepositorioEmArquivo repositorio = new AuditoriaRepositorioEmArquivo(arquivo);
        repositorio.salvar(CADASTRO);
        repositorio.salvar(REMOCAO);

        assertEquals(List.of(CADASTRO, REMOCAO), new AuditoriaRepositorioEmArquivo(arquivo).listarTodos());
    }

    @Test
    void nao_deve_manter_o_registro_quando_a_gravacao_falha() {
        AuditoriaRepositorioEmArquivo repositorio =
                new AuditoriaRepositorioEmArquivo(pasta.resolve("inexistente/auditoria.bin"));

        assertThrows(PersistenciaException.class, () -> repositorio.salvar(CADASTRO));
        assertTrue(repositorio.listarTodos().isEmpty());
    }

    @Test
    void deve_lancar_persistencia_exception_quando_arquivo_esta_corrompido() throws IOException {
        Path arquivo = pasta.resolve("auditoria.bin");
        Files.writeString(arquivo, "isto não é um arquivo serializado");

        assertThrows(PersistenciaException.class, () -> new AuditoriaRepositorioEmArquivo(arquivo));
    }

    @Test
    void repositorio_em_memoria_deve_guardar_na_ordem() {
        AuditoriaRepositorioEmMemoria repositorio = new AuditoriaRepositorioEmMemoria();
        repositorio.salvar(CADASTRO);
        repositorio.salvar(REMOCAO);

        assertEquals(List.of(CADASTRO, REMOCAO), repositorio.listarTodos());
        assertThrows(NullPointerException.class, () -> repositorio.salvar(null));
    }
}
