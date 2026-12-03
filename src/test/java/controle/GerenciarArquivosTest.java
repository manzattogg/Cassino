package src.test.java.controle;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.controle.GerenciarArquivos;
import src.main.java.excecoes.PersistenciaException;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.RegistroJogada;

/** Usa o jogadores.json da pasta do projeto: o arquivo real e guardado antes e devolvido depois de cada teste. */
public class GerenciarArquivosTest {

    private interface Corpo { void rodar(GerenciarArquivos g) throws Exception; }

    private void comArquivoLimpo(Corpo corpo) throws Exception {
        File arquivo = new File("jogadores.json");
        byte[] original = arquivo.exists() ? Files.readAllBytes(arquivo.toPath()) : null;
        Files.deleteIfExists(arquivo.toPath());
        try {
            corpo.rodar(new GerenciarArquivos());
        } finally {
            Files.deleteIfExists(arquivo.toPath());
            if (original != null) {
                Files.write(Path.of("jogadores.json"), original);
            }
        }
    }

    @Test
    void semArquivoACarregarDevolveListaVazia() throws Exception {
        comArquivoLimpo(g -> assertTrue(g.carregarJogadores().isEmpty()));
    }

    @Test
    void cadastrarSalvaEBuscarEncontra() throws Exception {
        comArquivoLimpo(g -> {
            assertTrue(g.cadastrarJogador(new Jogador("diego", "123", 1000)));
            Jogador achado = g.buscarJogador("diego");
            assertNotNull(achado);
            assertEquals("123", achado.getSenha());
            assertEquals(1000, achado.getFichas());
        });
    }

    @Test
    void cadastrarUsuarioRepetidoDevolveFalseENaoDuplica() throws Exception {
        comArquivoLimpo(g -> {
            assertTrue(g.cadastrarJogador(new Jogador("diego", "123", 1000)));
            assertFalse(g.cadastrarJogador(new Jogador("diego", "outra", 5)));
            assertEquals(1, g.carregarJogadores().size());
            assertEquals("123", g.buscarJogador("diego").getSenha());
        });
    }

    @Test
    void buscarUsuarioInexistenteDevolveNull() throws Exception {
        comArquivoLimpo(g -> assertNull(g.buscarJogador("ninguem")));
    }

    @Test
    void atualizarJogadorGravaOsNovosDados() throws Exception {
        comArquivoLimpo(g -> {
            Jogador j = new Jogador("diego", "123", 1000);
            g.cadastrarJogador(j);
            j.adicionarFichas(500);
            j.adicionarRegistro(new RegistroJogada(TipoJogo.ROLETA, 100, true, 200));
            g.atualizarJogador(j);

            Jogador lido = new GerenciarArquivos().buscarJogador("diego");
            assertEquals(1500, lido.getFichas());
            assertEquals(1, lido.getHistorico().size());
            assertEquals(TipoJogo.ROLETA, lido.getHistorico().get(0).getJogo());
            assertEquals(200, lido.getHistorico().get(0).getPremio());
        });
    }

    @Test
    void atualizarJogadorQueNaoExisteNaoCriaNada() throws Exception {
        comArquivoLimpo(g -> {
            g.cadastrarJogador(new Jogador("a", "1", 10));
            g.atualizarJogador(new Jogador("fantasma", "x", 99));
            assertEquals(1, g.carregarJogadores().size());
        });
    }

    @Test
    void salvarVariosJogadoresEMantemAOrdem() throws Exception {
        comArquivoLimpo(g -> {
            g.cadastrarJogador(new Jogador("a", "1", 10));
            g.cadastrarJogador(new Jogador("b", "2", 20));
            g.cadastrarJogador(new Jogador("c", "3", 30));
            List<Jogador> todos = g.carregarJogadores();
            assertEquals(3, todos.size());
            assertEquals("a", todos.get(0).getUsuario());
            assertEquals("c", todos.get(2).getUsuario());
        });
    }

    @Test
    void arquivoVazioOuCorrompidoNaoQuebraOCarregamento() throws Exception {
        comArquivoLimpo(g -> {
            Files.writeString(Path.of("jogadores.json"), "");
            assertTrue(g.carregarJogadores().isEmpty());
        });
    }

    @Test
    void jsonCorrompidoNaoLancaExcecaoEGuardaUmaCopia() throws Exception {
        Path copia = Path.of("jogadores.json.corrompido");
        byte[] copiaOriginal = Files.exists(copia) ? Files.readAllBytes(copia) : null;
        try {
            comArquivoLimpo(g -> {
                Files.writeString(Path.of("jogadores.json"), "[{\"usuario\":\"ana\",");
                assertTrue(g.carregarJogadores().isEmpty());
                assertFalse(Files.exists(Path.of("jogadores.json")), "o arquivo ruim deveria sair do caminho");
                assertEquals("[{\"usuario\":\"ana\",", Files.readString(copia));
                // depois disso o cassino volta a funcionar normalmente
                assertTrue(g.cadastrarJogador(new Jogador("ana", "123", 1000)));
                assertNotNull(g.buscarJogador("ana"));
            });
        } finally {
            Files.deleteIfExists(copia);
            if (copiaOriginal != null) {
                Files.write(copia, copiaOriginal);
            }
        }
    }

    @Test
    void entradasNulasOuSemUsuarioSaoIgnoradas() throws Exception {
        comArquivoLimpo(g -> {
            Files.writeString(Path.of("jogadores.json"), "[null, {}, {\"usuario\":\"ana\",\"senha\":\"1\",\"fichas\":5}]");
            List<Jogador> todos = g.carregarJogadores();
            assertEquals(1, todos.size());
            assertEquals("ana", todos.get(0).getUsuario());
        });
    }

    @Test
    void jsonSemHistoricoNaoQuebra() throws Exception {
        comArquivoLimpo(g -> {
            Files.writeString(Path.of("jogadores.json"), "[{\"usuario\":\"ana\",\"senha\":\"1\",\"fichas\":5}]");
            Jogador ana = g.buscarJogador("ana");
            assertNotNull(ana.getHistorico());
            assertTrue(ana.getHistorico().isEmpty());
            ana.adicionarRegistro(new RegistroJogada(TipoJogo.DADOS, 5, false, 0));
            assertEquals(1, ana.getHistorico().size());
        });
    }

    @Test
    void falhaAoGravarLancaPersistenciaExceptionESemEstragarOArquivo() throws Exception {
        Path tmp = Path.of("jogadores.json.tmp");
        comArquivoLimpo(g -> {
            g.cadastrarJogador(new Jogador("ana", "1", 10));
            String antes = Files.readString(Path.of("jogadores.json"));
            // uma pasta no lugar do arquivo temporário faz a gravação falhar
            Files.createDirectory(tmp);
            try {
                assertThrows(PersistenciaException.class, () -> g.cadastrarJogador(new Jogador("bia", "2", 20)));
            } finally {
                Files.deleteIfExists(tmp);
            }
            assertEquals(antes, Files.readString(Path.of("jogadores.json")), "o arquivo original deve ficar intacto");
            assertEquals(1, g.carregarJogadores().size());
        });
    }
}
