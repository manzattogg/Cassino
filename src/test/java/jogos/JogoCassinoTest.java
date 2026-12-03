package src.test.java.jogos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaBlackjack;
import src.main.java.apostas.ApostaPalpite;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoBlackjack;
import src.main.java.jogos.JogoDados;
import src.main.java.jogos.PalpiteDados;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;

public class JogoCassinoTest {

    @Test
    void apostaNulaLancaExcecao() {
        JogoDados jogo = new JogoDados();
        Jogador j = new Jogador("a", "b", 100);
        assertThrows(ApostaInvalidaException.class, () -> jogo.iniciarJogo(j, null));
        assertEquals(100, j.getFichas());
    }

    @Test
    void apostaMaiorQueOSaldoLancaExcecaoESaldoNaoMuda() throws ApostaInvalidaException {
        JogoDados jogo = new JogoDados();
        Jogador j = new Jogador("a", "b", 100);
        ApostaPalpite aposta = new ApostaPalpite(101, PalpiteDados.IGUAL_A_7);
        assertThrows(FichasInsuficientesException.class, () -> jogo.iniciarJogo(j, aposta));
        assertEquals(100, j.getFichas());
    }

    @Test
    void apostaDeTodoOSaldoEPermitida() throws Exception {
        JogoDados jogo = new JogoDados();
        Jogador j = new Jogador("a", "b", 100);
        jogo.iniciarJogo(j, new ApostaPalpite(100, PalpiteDados.IGUAL_A_7));
        assertTrue(j.getFichas() == 0 || j.getFichas() == 400);
    }

    @Test
    void desistirSemRodadaLancaExcecao() {
        JogoBlackjack jogo = new JogoBlackjack();
        assertThrows(ApostaInvalidaException.class, jogo::desistir);
    }

    @Test
    void naoIniciaNovaRodadaComOutraAberta() throws Exception {
        for (int i = 0; i < 100; i++) {
            JogoBlackjack jogo = new JogoBlackjack();
            Jogador j = new Jogador("a", "b", 1000);
            jogo.iniciarJogo(j, new ApostaBlackjack(100));
            if (!jogo.isRodadaEmAndamento()) {
                continue;
            }
            int antes = j.getFichas();
            assertThrows(IllegalStateException.class, () -> jogo.iniciarJogo(j, new ApostaBlackjack(100)));
            assertEquals(antes, j.getFichas());
            return;
        }
        fail("nao conseguiu montar o cenario");
    }

    @Test
    void jogoGuardaJogadorEApostaDaRodada() throws Exception {
        JogoDados jogo = new JogoDados();
        Jogador j = new Jogador("a", "b", 100);
        ApostaPalpite aposta = new ApostaPalpite(10, PalpiteDados.MAIOR_QUE_7);
        jogo.iniciarJogo(j, aposta);
        assertSame(j, jogo.getJogador());
        assertSame(aposta, jogo.getAposta());
    }

    @Test
    void apostaForaDosLimitesDaMesaLancaExcecaoESaldoNaoMuda() throws ApostaInvalidaException {
        Jogador j = new Jogador("a", "b", 10000);
        int max = TipoJogo.DADOS.getApostaMaxima();
        int min = TipoJogo.DADOS.getApostaMinima();
        assertThrows(ApostaInvalidaException.class,
                () -> new JogoDados().iniciarJogo(j, new ApostaPalpite(max + 1, PalpiteDados.IGUAL_A_7)));
        if (min > 1) {
            assertThrows(ApostaInvalidaException.class,
                    () -> new JogoDados().iniciarJogo(j, new ApostaPalpite(min - 1, PalpiteDados.IGUAL_A_7)));
        }
        assertEquals(10000, j.getFichas());
    }

    @Test
    void apostaNosLimitesExatosEAceita() throws Exception {
        Jogador j = new Jogador("a", "b", 10000);
        new JogoDados().iniciarJogo(j, new ApostaPalpite(TipoJogo.DADOS.getApostaMinima(), PalpiteDados.IGUAL_A_7));
        new JogoDados().iniciarJogo(j, new ApostaPalpite(TipoJogo.DADOS.getApostaMaxima(), PalpiteDados.IGUAL_A_7));
    }

    @Test
    void todaMesaTemLimitesCoerentes() {
        for (TipoJogo t : TipoJogo.values()) {
            assertTrue(t.getApostaMinima() > 0, t + " minimo");
            assertTrue(t.getApostaMaxima() >= t.getApostaMinima(), t + " maximo");
        }
    }
}
