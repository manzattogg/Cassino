package src.test.java.jogos;

import java.util.Random;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaCacaNiquel;
import src.main.java.jogos.JogoCacaNiquel;
import src.main.java.jogos.RoloVirtual;
import src.main.java.jogos.SimbolosCacaNiquel;
import src.main.java.modelos.Jogador;

public class JogoCacaNiquelTest {

    @Test
    void saldoFinalSoPodeSerPerdaOuUmPremioDaTabela() throws Exception {
        for (int i = 0; i < 2000; i++) {
            JogoCacaNiquel jogo = new JogoCacaNiquel();
            Jogador j = new Jogador("a", "b", 1000);
            jogo.iniciarJogo(j, new ApostaCacaNiquel(10));
            int premio = j.getFichas() - 990;
            boolean valido = premio == 0;
            for (SimbolosCacaNiquel s : SimbolosCacaNiquel.values()) {
                if (premio == 10 * s.getMultiplicador()) valido = true;
            }
            assertTrue(valido, "premio fora da tabela: " + premio);
        }
    }

    @Test
    void aRodadaTerminaSozinha() throws Exception {
        JogoCacaNiquel jogo = new JogoCacaNiquel();
        jogo.iniciarJogo(new Jogador("a", "b", 100), new ApostaCacaNiquel(10));
        assertThrows(IllegalStateException.class, () -> jogo.encerrarRodada(0));
    }

    @Test
    void roloComUmSoSimboloSempreSorteiaEsseSimbolo() {
        RoloVirtual rolo = new RoloVirtual();
        rolo.adicionarSimbolo(SimbolosCacaNiquel.SINO, 5);
        Random r = new Random();
        for (int i = 0; i < 100; i++) {
            assertEquals(SimbolosCacaNiquel.SINO, rolo.girar(r));
        }
    }

    @Test
    void simboloComQuantidadeZeroOuNegativaNaoEntraNoRolo() {
        RoloVirtual rolo = new RoloVirtual();
        rolo.adicionarSimbolo(SimbolosCacaNiquel.SETE, 0);
        rolo.adicionarSimbolo(SimbolosCacaNiquel.LIMAO, -3);
        rolo.adicionarSimbolo(SimbolosCacaNiquel.CEREJA, 1);
        Random r = new Random();
        for (int i = 0; i < 100; i++) {
            assertEquals(SimbolosCacaNiquel.CEREJA, rolo.girar(r));
        }
    }

    @Test
    void simboloComMaisPesoSaiMaisVezes() {
        RoloVirtual rolo = new RoloVirtual();
        rolo.adicionarSimbolo(SimbolosCacaNiquel.SETE, 1);
        rolo.adicionarSimbolo(SimbolosCacaNiquel.CEREJA, 19);
        Random r = new Random(42);
        int setes = 0;
        int total = 20000;
        for (int i = 0; i < total; i++) {
            if (rolo.girar(r) == SimbolosCacaNiquel.SETE) setes++;
        }
        double proporcao = (double) setes / total;
        assertTrue(proporcao > 0.03 && proporcao < 0.07, "proporcao de setes: " + proporcao);
    }

    @Test
    void multiplicadoresDaTabelaDePagamento() {
        assertEquals(0, SimbolosCacaNiquel.NENHUM.getMultiplicador());
        assertEquals(2, SimbolosCacaNiquel.CEREJA.getMultiplicador());
        assertEquals(25, SimbolosCacaNiquel.SETE.getMultiplicador());
    }
}
