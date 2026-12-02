package src.test.java.modelos;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.Ranking;

public class RankingTest {

    @Test
    void ordenaDoMaiorParaOMenorSaldo() {
        List<Jogador> todos = new ArrayList<>();
        todos.add(new Jogador("a", "1", 50));
        todos.add(new Jogador("b", "1", 300));
        todos.add(new Jogador("c", "1", 120));
        List<Jogador> top = new Ranking(todos).getJogadoresOrdenados();
        assertEquals("b", top.get(0).getUsuario());
        assertEquals("c", top.get(1).getUsuario());
        assertEquals("a", top.get(2).getUsuario());
    }

    @Test
    void mantemTodosOsJogadoresEComecaPeloMaior() {
        List<Jogador> todos = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            todos.add(new Jogador("j" + i, "1", i));
        }
        List<Jogador> ordenados = new Ranking(todos).getJogadoresOrdenados();
        assertEquals(15, ordenados.size());
        assertEquals(14, ordenados.get(0).getFichas());
        assertEquals(0, ordenados.get(14).getFichas());
    }

    @Test
    void listaVaziaDevolveListaVazia() {
        assertTrue(new Ranking(new ArrayList<>()).getJogadoresOrdenados().isEmpty());
    }

    @Test
    void naoAlteraAListaOriginal() {
        List<Jogador> todos = new ArrayList<>();
        todos.add(new Jogador("a", "1", 1));
        todos.add(new Jogador("b", "1", 2));
        new Ranking(todos).getJogadoresOrdenados();
        assertEquals("a", todos.get(0).getUsuario());
    }
}
