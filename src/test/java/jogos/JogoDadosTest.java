package src.test.java.jogos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaPalpite;
import src.main.java.jogos.JogoDados;
import src.main.java.jogos.PalpiteDados;
import src.main.java.modelos.Jogador;

public class JogoDadosTest {

    @Test
    void saldoFinalSempreBateComAApostaEOPremio() throws Exception {
        for (PalpiteDados palpite : PalpiteDados.values()) {
            for (int i = 0; i < 300; i++) {
                JogoDados jogo = new JogoDados();
                Jogador j = new Jogador("a", "b", 1000);
                jogo.iniciarJogo(j, new ApostaPalpite(10, palpite));
                int ganho = 10 * palpite.getMultiplicador();
                assertTrue(j.getFichas() == 990 || j.getFichas() == 990 + ganho,
                        palpite + ": saldo inesperado " + j.getFichas());
            }
        }
    }

    @Test
    void aRodadaTerminaSozinha() throws Exception {
        JogoDados jogo = new JogoDados();
        Jogador j = new Jogador("a", "b", 1000);
        jogo.iniciarJogo(j, new ApostaPalpite(10, PalpiteDados.MAIOR_QUE_7));
        assertThrows(IllegalStateException.class, () -> jogo.encerrarRodada(0));
    }

    @Test
    void osTresPalpitesJuntosCobremTodasAsSomasUmaVezCada() {
        for (int soma = 2; soma <= 12; soma++) {
            int quantos = 0;
            for (PalpiteDados p : PalpiteDados.values()) {
                if (p.ganhou(soma)) quantos++;
            }
            assertEquals(1, quantos, "soma " + soma);
        }
    }
}
