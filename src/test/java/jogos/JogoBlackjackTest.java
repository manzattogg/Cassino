package src.test.java.jogos;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaBlackjack;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoBlackjack;
import src.main.java.modelos.Carta;
import src.main.java.modelos.Naipe;
import src.main.java.modelos.ValorCarta;
import src.main.java.modelos.Jogador;

public class JogoBlackjackTest {

    private final JogoBlackjack jogo = new JogoBlackjack();

    private List<Carta> mao(ValorCarta... valores) {
        List<Carta> m = new ArrayList<>();
        for (ValorCarta v : valores) {
            m.add(new Carta(Naipe.COPAS, v));
        }
        return m;
    }

    @Test
    void valorDeCadaCarta() {
        assertEquals(11, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.AS)));
        assertEquals(2, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.DOIS)));
        assertEquals(9, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.NOVE)));
        assertEquals(10, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.DEZ)));
        assertEquals(10, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.VALETE)));
        assertEquals(10, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.DAMA)));
        assertEquals(10, jogo.calcularValorCarta(new Carta(Naipe.OUROS, ValorCarta.REI)));
    }

    @Test
    void asEReiFazemVinteEUm() {
        assertEquals(21, jogo.calcularValorMao(mao(ValorCarta.AS, ValorCarta.REI)));
    }

    @Test
    void doisAsesValemDozeNaoVinteEDois() {
        assertEquals(12, jogo.calcularValorMao(mao(ValorCarta.AS, ValorCarta.AS)));
    }

    @Test
    void asVira1QuandoEstouraria() {
        assertEquals(15, jogo.calcularValorMao(mao(ValorCarta.AS, ValorCarta.NOVE, ValorCarta.CINCO)));
        assertEquals(21, jogo.calcularValorMao(mao(ValorCarta.AS, ValorCarta.AS, ValorCarta.NOVE)));
    }

    @Test
    void maoSemAsPodeEstourar() {
        assertEquals(25, jogo.calcularValorMao(mao(ValorCarta.REI, ValorCarta.DAMA, ValorCarta.CINCO)));
    }

    @Test
    void maoVaziaVale0() {
        assertEquals(0, jogo.calcularValorMao(new ArrayList<>()));
    }

    @Test
    void depoisDeIniciarAApostaFoiCobradaEOResultadoEValido() throws Exception {
        for (int i = 0; i < 500; i++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 1000);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            int f = jogador.getFichas();
            // 900 = rodada aberta ou derrota, 1000 = empate, 1150 = blackjack natural
            assertTrue(f == 900 || f == 1000 || f == 1150, "saldo inesperado: " + f);
        }
    }

    @Test
    void partidaCompletaTerminaComUmResultadoValido() throws Exception {
        for (int i = 0; i < 500; i++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 1000);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            try {
                j.parar();
            } catch (ApostaInvalidaException rodadaJaTerminou) {
                // blackjack natural ou dealer com 21: a rodada ja tinha acabado
            }
            int f = jogador.getFichas();
            assertTrue(f == 900 || f == 1000 || f == 1100 || f == 1150, "saldo inesperado: " + f);
            assertFalse(j.isRodadaEmAndamento());
        }
    }

    @Test
    void pedirCartasAteEstourarPerdeAAposta() throws Exception {
        int estouros = 0;
        for (int i = 0; i < 300; i++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 1000);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            try {
                for (int k = 0; k < 15; k++) {
                    j.pedirCartaJogador();
                }
            } catch (ApostaInvalidaException rodadaJaTerminou) {
                estouros++;
            }
            assertTrue(jogador.getFichas() <= 1150);
        }
        assertTrue(estouros > 0, "nenhuma rodada terminou por estouro");
    }

    @Test
    void dobrarCobraODobroERecebeSoMaisUmaCarta() throws Exception {
        // repete até cair numa mão sem blackjack natural (quando a rodada já termina na distribuição)
        for (int tentativa = 0; tentativa < 100; tentativa++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 1000);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            assertTrue(j.podeDobrar());
            j.dobrar();
            assertEquals(200, j.getAposta().getValor());
            assertEquals(3, j.getMaoJogador().size());
            assertFalse(j.isRodadaEmAndamento());
            int premio = jogador.getFichas() - 800;
            assertTrue(premio == 0 || premio == 200 || premio == 400, "premio inesperado: " + premio);
            return;
        }
        fail("nao conseguiu iniciar uma rodada sem blackjack natural");
    }

    @Test
    void naoDobraSemFichasSuficientes() throws Exception {
        for (int tentativa = 0; tentativa < 100; tentativa++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 150);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            assertThrows(FichasInsuficientesException.class, j::dobrar);
            assertEquals(50, jogador.getFichas());
            assertEquals(100, j.getAposta().getValor());
            return;
        }
        fail("nao conseguiu iniciar uma rodada sem blackjack natural");
    }

    @Test
    void naoDobraDepoisDePedirCarta() throws Exception {
        for (int tentativa = 0; tentativa < 200; tentativa++) {
            JogoBlackjack j = new JogoBlackjack();
            j.iniciarJogo(new Jogador("a", "b", 1000), new ApostaBlackjack(100));
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            j.pedirCartaJogador();
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            assertFalse(j.podeDobrar());
            assertThrows(ApostaInvalidaException.class, j::dobrar);
            return;
        }
        fail("nao conseguiu montar o cenario");
    }

    @Test
    void naoPedeCartaSemRodada() {
        assertThrows(ApostaInvalidaException.class, jogo::pedirCartaJogador);
        assertThrows(ApostaInvalidaException.class, jogo::parar);
    }

    @Test
    void desistirPerdeAApostaEEncerraARodada() throws Exception {
        for (int i = 0; i < 100; i++) {
            JogoBlackjack j = new JogoBlackjack();
            Jogador jogador = new Jogador("a", "b", 1000);
            j.iniciarJogo(jogador, new ApostaBlackjack(100));
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            j.desistir();
            assertFalse(j.isRodadaEmAndamento());
            assertEquals(900, jogador.getFichas());
            return;
        }
        fail("nao conseguiu montar o cenario");
    }

    @Test
    void dobrarNaoAlteraAApostaCriadaPorFora() throws Exception {
        for (int i = 0; i < 100; i++) {
            JogoBlackjack j = new JogoBlackjack();
            ApostaBlackjack original = new ApostaBlackjack(100);
            j.iniciarJogo(new Jogador("a", "b", 1000), original);
            if (!j.isRodadaEmAndamento()) {
                continue;
            }
            j.dobrar();
            assertEquals(100, original.getValor());
            assertEquals(200, j.getAposta().getValor());
            return;
        }
        fail("nao conseguiu montar o cenario");
    }
}
