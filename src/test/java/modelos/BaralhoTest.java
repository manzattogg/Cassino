package src.test.java.modelos;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.modelos.Baralho;
import src.main.java.modelos.Carta;

public class BaralhoTest {

    @Test
    void baralhoNovoTem52CartasDiferentes() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        assertEquals(52, b.cartas.size());
        Set<String> unicas = new HashSet<>();
        for (Carta c : b.cartas) {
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
        assertEquals(51, b.cartas.size());
    }

    @Test
    void comprarEmBaralhoVazioReiniciaOBaralho() {
        Baralho b = new Baralho();
        Carta c = b.comprarCarta();
        assertNotNull(c);
        assertEquals(51, b.cartas.size());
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
        assertEquals(0, b.cartas.size());
    }

    @Test
    void embaralharMantemAsMesmasCartas() {
        Baralho b = new Baralho();
        b.iniciarBaralho();
        b.embaralhar();
        assertEquals(52, b.cartas.size());
    }
}
