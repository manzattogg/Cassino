package src.test.java.jogos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.jogos.PalpiteDados;
import src.main.java.jogos.PalpiteFixoRoleta;
import src.main.java.jogos.PalpiteNumRoleta;

public class PalpitesTest {

    @Test
    void todoNumeroDe1a36EVermelhoOuPretoNuncaOsDois() {
        for (int n = 1; n <= 36; n++) {
            boolean v = PalpiteFixoRoleta.VERMELHO.ganhou(n);
            boolean p = PalpiteFixoRoleta.PRETO.ganhou(n);
            assertTrue(v != p, "numero " + n + " deveria ser de exatamente uma cor");
        }
    }

    @Test
    void existem18Vermelhos18Pretos18Pares18Impares() {
        int v = 0, p = 0, par = 0, imp = 0;
        for (int n = 1; n <= 36; n++) {
            if (PalpiteFixoRoleta.VERMELHO.ganhou(n)) v++;
            if (PalpiteFixoRoleta.PRETO.ganhou(n)) p++;
            if (PalpiteFixoRoleta.PAR.ganhou(n)) par++;
            if (PalpiteFixoRoleta.IMPAR.ganhou(n)) imp++;
        }
        assertEquals(18, v);
        assertEquals(18, p);
        assertEquals(18, par);
        assertEquals(18, imp);
    }

    @Test
    void zeroNaoGanhaEmNenhumPalpiteFixo() {
        for (PalpiteFixoRoleta p : PalpiteFixoRoleta.values()) {
            assertFalse(p.ganhou(0), p + " nao deveria ganhar no zero");
        }
    }

    @Test
    void palpitesFixosPagamDobroExcetoDuzias() {
        for (PalpiteFixoRoleta p : PalpiteFixoRoleta.values()) {
            boolean duzia = p.name().endsWith("_DUZIA");
            assertEquals(duzia ? 3 : 2, p.getMultiplicador(), p.name());
        }
    }

    @Test
    void numeroExatoSoGanhaNoNumeroEscolhido() {
        PalpiteNumRoleta p = new PalpiteNumRoleta(0);
        assertTrue(p.ganhou(0));
        assertFalse(p.ganhou(1));
        PalpiteNumRoleta q = new PalpiteNumRoleta(36);
        assertTrue(q.ganhou(36));
    }

    @Test
    void numeroForaDe0a36LancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new PalpiteNumRoleta(-1));
        assertThrows(IllegalArgumentException.class, () -> new PalpiteNumRoleta(37));
    }

    @Test
    void menorQueSeteGanhaDe2a6() {
        for (int soma = 2; soma <= 12; soma++) {
            assertEquals(soma <= 6, PalpiteDados.MENOR_QUE_7.ganhou(soma), "soma " + soma);
        }
    }

    @Test
    void maiorQueSeteGanhaDe8a12() {
        for (int soma = 2; soma <= 12; soma++) {
            assertEquals(soma >= 8, PalpiteDados.MAIOR_QUE_7.ganhou(soma), "soma " + soma);
        }
    }

    @Test
    void igualASeteGanhaSoNoSete() {
        for (int soma = 2; soma <= 12; soma++) {
            assertEquals(soma == 7, PalpiteDados.IGUAL_A_7.ganhou(soma), "soma " + soma);
        }
    }

    @Test
    void multiplicadoresDosDados() {
        assertEquals(2, PalpiteDados.MENOR_QUE_7.getMultiplicador());
        assertEquals(2, PalpiteDados.MAIOR_QUE_7.getMultiplicador());
        assertEquals(4, PalpiteDados.IGUAL_A_7.getMultiplicador());
    }

    @Test
    void duziasCobremDe1a36SemSobreposicao() {
        PalpiteFixoRoleta[] duzias = {PalpiteFixoRoleta.PRIMEIRA_DUZIA, PalpiteFixoRoleta.SEGUNDA_DUZIA,
                PalpiteFixoRoleta.TERCEIRA_DUZIA};
        for (int n = 1; n <= 36; n++) {
            int acertos = 0;
            for (PalpiteFixoRoleta d : duzias) {
                if (d.ganhou(n)) acertos++;
            }
            assertEquals(1, acertos, "numero " + n + " deveria estar em exatamente uma duzia");
        }
        assertTrue(PalpiteFixoRoleta.PRIMEIRA_DUZIA.ganhou(12));
        assertTrue(PalpiteFixoRoleta.SEGUNDA_DUZIA.ganhou(13));
        assertTrue(PalpiteFixoRoleta.TERCEIRA_DUZIA.ganhou(36));
        assertEquals(3, PalpiteFixoRoleta.PRIMEIRA_DUZIA.getMultiplicador());
    }

    @Test
    void metadesDividemEm18() {
        assertTrue(PalpiteFixoRoleta.PRIMEIRA_METADE.ganhou(18));
        assertFalse(PalpiteFixoRoleta.PRIMEIRA_METADE.ganhou(19));
        assertTrue(PalpiteFixoRoleta.SEGUNDA_METADE.ganhou(19));
        assertEquals(2, PalpiteFixoRoleta.SEGUNDA_METADE.getMultiplicador());
    }
}
