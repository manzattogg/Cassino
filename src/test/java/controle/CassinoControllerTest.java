package src.test.java.controle;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.controle.CassinoController;
import src.main.java.excecoes.BonusIndisponivelException;
import src.main.java.excecoes.LoginInvalidoException;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;

/** Usa o jogadores.json da pasta do projeto: o arquivo real e guardado antes e devolvido depois de cada teste. */
public class CassinoControllerTest {

    private interface Corpo { void rodar(CassinoController c) throws Exception; }

    private void comArquivoLimpo(Corpo corpo) throws Exception {
        File arquivo = new File("jogadores.json");
        byte[] original = arquivo.exists() ? Files.readAllBytes(arquivo.toPath()) : null;
        Files.deleteIfExists(arquivo.toPath());
        try {
            corpo.rodar(new CassinoController());
        } finally {
            Files.deleteIfExists(arquivo.toPath());
            if (original != null) {
                Files.write(Path.of("jogadores.json"), original);
            }
        }
    }

    @Test
    void cadastroCriaJogadorComMilFichasEJaEntra() throws Exception {
        comArquivoLimpo(c -> {
            Jogador j = c.cadastrarNovoJogador("diego", "123");
            assertEquals(1000, j.getFichas());
            assertSame(j, c.getJogador());
        });
    }

    @Test
    void cadastroRejeitaUsuarioRepetidoCurtoESenhaCurta() throws Exception {
        comArquivoLimpo(c -> {
            c.cadastrarNovoJogador("diego", "123");
            assertThrows(LoginInvalidoException.class, () -> c.cadastrarNovoJogador("diego", "456"));
            assertThrows(LoginInvalidoException.class, () -> c.cadastrarNovoJogador("ab", "123"));
            assertThrows(LoginInvalidoException.class, () -> c.cadastrarNovoJogador("lucca", "12"));
            assertThrows(LoginInvalidoException.class, () -> c.cadastrarNovoJogador("   ", "123"));
        });
    }

    @Test
    void loginComSenhaCertaFuncionaEErradaFalha() throws Exception {
        comArquivoLimpo(c -> {
            c.cadastrarNovoJogador("diego", "123");
            c.sair();
            assertNull(c.getJogador());
            assertThrows(LoginInvalidoException.class, () -> c.autenticar("diego", "errada"));
            assertThrows(LoginInvalidoException.class, () -> c.autenticar("ninguem", "123"));
            assertThrows(LoginInvalidoException.class, () -> c.autenticar("", ""));
            assertEquals("diego", c.autenticar("diego", "123").getUsuario());
        });
    }

    @Test
    void loginIgnoraMaiusculasEMinusculas() throws Exception {
        comArquivoLimpo(c -> {
            c.cadastrarNovoJogador("Diego", "123");
            c.sair();
            assertEquals("Diego", c.autenticar("diego", "123").getUsuario());
            assertEquals("Diego", c.autenticar("DIEGO", "123").getUsuario());
            assertThrows(LoginInvalidoException.class, () -> c.autenticar("diego", "errada"));
            assertThrows(LoginInvalidoException.class, () -> c.cadastrarNovoJogador("DiEgO", "999"));
        });
    }

    @Test
    void jogadasERegistroSobrevivemAoSairEEntrarDeNovo() throws Exception {
        comArquivoLimpo(c -> {
            Jogador j = c.cadastrarNovoJogador("diego", "123");
            j.adicionarFichas(250);
            c.registrarJogada(TipoJogo.DADOS, 10, 40);
            c.sair();
            Jogador volta = c.autenticar("diego", "123");
            assertEquals(1250, volta.getFichas());
            assertEquals(1, volta.getHistorico().size());
            assertTrue(volta.getHistorico().get(0).isVitoria());
        });
    }

    @Test
    void registrarJogadaMarcaVitoriaSoQuandoPremioMaiorQueAposta() throws Exception {
        comArquivoLimpo(c -> {
            Jogador j = c.cadastrarNovoJogador("diego", "123");
            c.registrarJogada(TipoJogo.ROLETA, 10, 0);
            c.registrarJogada(TipoJogo.ROLETA, 10, 10);
            c.registrarJogada(TipoJogo.ROLETA, 10, 20);
            assertFalse(j.getHistorico().get(0).isVitoria());
            assertFalse(j.getHistorico().get(1).isVitoria());
            assertTrue(j.getHistorico().get(2).isVitoria());
        });
    }

    @Test
    void bonusSoLiberaComSaldoZerado() throws Exception {
        comArquivoLimpo(c -> {
            Jogador j = c.cadastrarNovoJogador("diego", "123");
            assertThrows(BonusIndisponivelException.class, c::resgatarBonusDiario);
            assertEquals(1000, j.getFichas());
            j.removerFichas(1000);
            c.resgatarBonusDiario();
            assertEquals(c.getValorBonus(), j.getFichas());
            assertThrows(BonusIndisponivelException.class, c::resgatarBonusDiario);
        });
    }

    @Test
    void bonusSoPodeSerResgatadoUmaVezPorDia() throws Exception {
        File arquivo = new File("jogadores.json");
        byte[] original = arquivo.exists() ? Files.readAllBytes(arquivo.toPath()) : null;
        Files.deleteIfExists(arquivo.toPath());
        try {
            Instant hoje = Instant.parse("2026-11-20T12:00:00Z");
            CassinoController c = new CassinoController(Clock.fixed(hoje, ZoneOffset.UTC));
            Jogador j = c.cadastrarNovoJogador("diego", "123");
            j.removerFichas(1000);
            c.resgatarBonusDiario();
            j.removerFichas(j.getFichas());
            assertThrows(BonusIndisponivelException.class, c::resgatarBonusDiario);
            c.sair();

            // no dia seguinte o bônus volta a ficar disponível (e a data gravada no arquivo é respeitada)
            CassinoController amanha = new CassinoController(Clock.fixed(hoje.plus(Duration.ofDays(1)), ZoneOffset.UTC));
            amanha.autenticar("diego", "123");
            amanha.resgatarBonusDiario();
            assertEquals(amanha.getValorBonus(), amanha.getJogador().getFichas());
        } finally {
            Files.deleteIfExists(arquivo.toPath());
            if (original != null) {
                Files.write(Path.of("jogadores.json"), original);
            }
        }
    }

    @Test
    void rankingVemOrdenadoPeloSaldoGravadoNoArquivo() throws Exception {
        comArquivoLimpo(c -> {
            c.cadastrarNovoJogador("pobre", "123").adicionarFichas(-900);
            c.sair();
            c.cadastrarNovoJogador("rico", "123").adicionarFichas(5000);
            c.sair();
            assertEquals("rico", c.getRanking(10).get(0).getUsuario());
            assertEquals("pobre", c.getRanking(10).get(1).getUsuario());
            assertEquals(1, c.getRanking(1).size());
        });
    }
}
