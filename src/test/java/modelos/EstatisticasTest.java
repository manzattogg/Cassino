package src.test.java.modelos;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Estatisticas;
import src.main.java.modelos.RegistroJogada;

public class EstatisticasTest {

    @Test
    void historicoVazioZeraTudo() {
        Estatisticas e = new Estatisticas(new ArrayList<>());
        assertEquals(0, e.getTotalJogadas());
        assertEquals(0, e.getMaiorPremio());
        assertEquals(0.0, e.getTaxaVitoria());
        assertEquals(0, e.getSaldoLiquido());
    }

    @Test
    void contaVitoriasDerrotasEmpatesEMaiorPremio() {
        List<RegistroJogada> h = new ArrayList<>();
        h.add(new RegistroJogada(TipoJogo.ROLETA, 10, true, 20));       // ganhou 20
        h.add(new RegistroJogada(TipoJogo.DADOS, 50, false, 0));        // perdeu
        h.add(new RegistroJogada(TipoJogo.BLACKJACK, 30, false, 30));   // empate
        h.add(new RegistroJogada(TipoJogo.CACA_NIQUEL, 10, true, 250)); // ganhou 250
        Estatisticas e = new Estatisticas(h);
        assertEquals(4, e.getTotalJogadas());
        assertEquals(2, e.getVitorias());
        assertEquals(1, e.getDerrotas());
        assertEquals(1, e.getEmpates());
        assertEquals(250, e.getMaiorPremio());
        assertEquals(50.0, e.getTaxaVitoria(), 1e-9);
        assertEquals((20 + 0 + 30 + 250) - (10 + 50 + 30 + 10), e.getSaldoLiquido());
    }
}
