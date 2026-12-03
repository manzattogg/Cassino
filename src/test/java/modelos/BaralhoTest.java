package src.test.java.modelos;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaBlackjack;
import src.main.java.jogos.JogoBlackjack;
import src.main.java.modelos.Baralho;
import src.main.java.modelos.Carta;
import src.main.java.modelos.Jogador;

public class BaralhoTest {

    @Test
    void baralhoNovoTem52CartasDiferentes() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        assertEquals(52, b.getQuantidade());
        Set<String> unicas = new HashSet<>();
        for (Carta c : b.getCartas()) {
            unicas.add(c.getNaipe() + "-" + c.getValor());
        }
        assertEquals(52, unicas.size());
    }

    @Test
    void comprarCartaTiraDoBaralho() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        Carta c = b.comprarCarta();
        assertNotNull(c);
        assertEquals(51, b.getQuantidade());
    }

    @Test
    void comprarEmBaralhoVazioReiniciaOBaralho() {
        Baralho b = new Baralho();
        Carta c = b.comprarCarta();
        assertNotNull(c);
        assertEquals(51, b.getQuantidade());
    }

    @Test
    void comprar52CartasNaoRepeteNenhuma() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        b.embaralhar();
        Set<String> vistas = new HashSet<>();
        for (int i = 0; i < 52; i++) {
            Carta c = b.comprarCarta();
            assertTrue(vistas.add(c.getNaipe() + "-" + c.getValor()), "carta repetida");
        }
        assertEquals(0, b.getQuantidade());
    }

    @Test
    void embaralharMantemAsMesmasCartas() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        b.embaralhar();
        assertEquals(52, b.getQuantidade());
    }

    @Test
    void reiniciarOBaralhoNaoAcumulaCartas() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        b.comprarCarta();
        b.iniciarBaralho();
        b.iniciarBaralho();
        assertEquals(52, b.getQuantidade());
    }

    @Test
    void blackjackNaoAcumulaCartasEntreRodadas() throws Exception {
        JogoBlackjack jogo = new JogoBlackjack();
        Jogador j = new Jogador("a", "b", 100000);
        for (int i = 0; i < 50; i++) {
            jogo.iniciarJogo(j, new ApostaBlackjack(10));
            if (jogo.isRodadaEmAndamento()) {
                jogo.parar();
            }
            int naMesa = jogo.getMaoJogador().size() + jogo.getMaoDealer().size();
            assertEquals(52, naMesa + jogo.getCartasNoBaralho(), "rodada " + i);
        }
    }

    @Test
    void cartasDoBaralhoNaoPodemSerAlteradasPorFora() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        assertThrows(UnsupportedOperationException.class, () -> b.getCartas().clear());
        assertEquals(52, b.getQuantidade());
    }
}
