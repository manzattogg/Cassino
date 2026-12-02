package src.test.java.modelos;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.RegistroJogada;

public class JogadorTest {

    @Test
    void construtorGuardaDadosEHistoricoVazio() {
        Jogador j = new Jogador("diego", "123", 1000);
        assertEquals("diego", j.getUsuario());
        assertEquals("123", j.getSenha());
        assertEquals(1000, j.getFichas());
        assertTrue(j.getHistorico().isEmpty());
    }

    @Test
    void adicionarFichasSoma() {
        Jogador j = new Jogador("a", "b", 100);
        j.adicionarFichas(50);
        assertEquals(150, j.getFichas());
    }

    @Test
    void removerFichasSubtrai() throws FichasInsuficientesException {
        Jogador j = new Jogador("a", "b", 100);
        j.removerFichas(40);
        assertEquals(60, j.getFichas());
    }

    @Test
    void removerTodasAsFichasEPermitido() throws FichasInsuficientesException {
        Jogador j = new Jogador("a", "b", 100);
        j.removerFichas(100);
        assertEquals(0, j.getFichas());
    }

    @Test
    void removerMaisQueOSaldoLancaExcecaoESaldoNaoMuda() {
        Jogador j = new Jogador("a", "b", 100);
        assertThrows(FichasInsuficientesException.class, () -> j.removerFichas(101));
        assertEquals(100, j.getFichas());
    }

    @Test
    void adicionarRegistroVaiParaOHistorico() {
        Jogador j = new Jogador("a", "b", 100);
        RegistroJogada r = new RegistroJogada(TipoJogo.DADOS, 10, true, 20);
        j.adicionarRegistro(r);
        assertEquals(1, j.getHistorico().size());
        assertEquals(r, j.getHistorico().get(0));
    }
}
