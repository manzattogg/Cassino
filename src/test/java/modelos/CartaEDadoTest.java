package src.test.java.modelos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.modelos.Carta;
import src.main.java.modelos.Dado;
import src.main.java.modelos.Naipe;
import src.main.java.modelos.ValorCarta;

public class CartaEDadoTest {

    @Test
    void cartaGuardaNaipeEValor() {
        Carta c = new Carta(Naipe.COPAS, ValorCarta.REI);
        assertEquals(Naipe.COPAS, c.getNaipe());
        assertEquals(ValorCarta.REI, c.getValor());
    }

    @Test
    void valoresNumericosDasCartas() {
        assertEquals(1, ValorCarta.AS.getValor());
        assertEquals(10, ValorCarta.DEZ.getValor());
        assertEquals(13, ValorCarta.REI.getValor());
        assertEquals("K", ValorCarta.REI.getSimbolo());
    }

    @Test
    void dadoComecaEmUm() {
        assertEquals(1, new Dado().getValor());
    }

    @Test
    void dadoSempreRolaEntre1e6() {
        Dado d = new Dado();
        boolean[] saiu = new boolean[7];
        for (int i = 0; i < 1000; i++) {
            d.rolar();
            assertTrue(d.getValor() >= 1 && d.getValor() <= 6, "valor fora de 1..6: " + d.getValor());
            saiu[d.getValor()] = true;
        }
        for (int v = 1; v <= 6; v++) {
            assertTrue(saiu[v], "o valor " + v + " nunca saiu");
        }
    }
}
