package src.test.java.modelos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.RegistroJogada;

public class RegistroJogadaTest {

    @Test
    void gettersDevolvemOQueFoiPassado() {
        RegistroJogada r = new RegistroJogada(TipoJogo.ROLETA, 50, false, 0);
        assertEquals(TipoJogo.ROLETA, r.getJogo());
        assertEquals(50, r.getAposta());
        assertFalse(r.isVitoria());
        assertEquals(0, r.getPremio());
    }
}
