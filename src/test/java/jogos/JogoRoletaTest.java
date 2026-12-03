package src.test.java.jogos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaPalpite;
import src.main.java.jogos.AvaliadorPalpite;
import src.main.java.jogos.JogoRoleta;
import src.main.java.jogos.PalpiteFixoRoleta;
import src.main.java.jogos.PalpiteNumRoleta;
import src.main.java.modelos.Jogador;

public class JogoRoletaTest {

    private void rodar(AvaliadorPalpite palpite) throws Exception {
        for (int i = 0; i < 300; i++) {
            JogoRoleta jogo = new JogoRoleta();
            Jogador j = new Jogador("a", "b", 1000);
            jogo.iniciarJogo(j, new ApostaPalpite(10, palpite));
            int sorteado = jogo.getUltimoResultado();
            assertTrue(sorteado >= 0 && sorteado <= 36, "numero fora de 0..36: " + sorteado);
            int esperado = 990 + (palpite.ganhou(sorteado) ? 10 * palpite.getMultiplicador() : 0);
            assertEquals(esperado, j.getFichas());
        }
    }

    @Test
    void apostaEmCorBateComONumeroSorteado() throws Exception {
        rodar(PalpiteFixoRoleta.VERMELHO);
        rodar(PalpiteFixoRoleta.PRETO);
    }

    @Test
    void apostaEmParImparBateComONumeroSorteado() throws Exception {
        rodar(PalpiteFixoRoleta.PAR);
        rodar(PalpiteFixoRoleta.IMPAR);
    }

    @Test
    void apostaEmNumeroBateComONumeroSorteado() throws Exception {
        rodar(new PalpiteNumRoleta(7));
    }

    @Test
    void roletaSorteiaTodosOsNumeros() throws Exception {
        boolean[] saiu = new boolean[37];
        for (int i = 0; i < 5000; i++) {
            JogoRoleta jogo = new JogoRoleta();
            jogo.iniciarJogo(new Jogador("a", "b", 100), new ApostaPalpite(5, PalpiteFixoRoleta.PAR));
            saiu[jogo.getUltimoResultado()] = true;
        }
        for (int n = 0; n <= 36; n++) {
            assertTrue(saiu[n], "o numero " + n + " nunca saiu");
        }
    }
}
