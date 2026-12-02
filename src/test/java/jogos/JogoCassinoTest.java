package src.test.java.jogos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaPalpite;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoDados;
import src.main.java.jogos.PalpiteDados;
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
    void encerrarRodadaSemRodadaLancaExcecao() {
        JogoDados jogo = new JogoDados();
        assertThrows(IllegalStateException.class, () -> jogo.encerrarRodada(10));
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
}
