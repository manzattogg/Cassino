package src.test.java.apostas;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.main.java.apostas.ApostaBlackjack;
import src.main.java.apostas.ApostaCacaNiquel;
import src.main.java.apostas.ApostaPalpite;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.jogos.PalpiteDados;
import src.main.java.jogos.PalpiteFixoRoleta;
import src.main.java.jogos.PalpiteNumRoleta;
import src.main.java.jogos.ResultadosBlackjack;
import src.main.java.jogos.SimbolosCacaNiquel;

public class ApostaTest {

    @Test
    void valorZeroOuNegativoLancaExcecao() {
        assertThrows(ApostaInvalidaException.class, () -> new ApostaBlackjack(0));
        assertThrows(ApostaInvalidaException.class, () -> new ApostaCacaNiquel(-5));
        assertThrows(ApostaInvalidaException.class, () -> new ApostaPalpite(0, PalpiteDados.IGUAL_A_7));
    }

    @Test
    void getValorEDobrarAposta() throws ApostaInvalidaException {
        ApostaBlackjack a = new ApostaBlackjack(30);
        assertEquals(30, a.getValor());
        ApostaBlackjack d = a.dobrada();
        assertEquals(60, d.getValor());
        assertEquals(30, a.getValor());
    }

    @Test
    void premiosDoBlackjack() throws ApostaInvalidaException {
        ApostaBlackjack a = new ApostaBlackjack(100);
        assertEquals(200, a.calcularPremio(ResultadosBlackjack.VITORIA));
        assertEquals(250, a.calcularPremio(ResultadosBlackjack.BLACKJACK_NATURAL));
        assertEquals(100, a.calcularPremio(ResultadosBlackjack.EMPATE));
        assertEquals(0, a.calcularPremio(ResultadosBlackjack.DERROTA));
    }

    @Test
    void premiosDoCacaNiquel() throws ApostaInvalidaException {
        ApostaCacaNiquel a = new ApostaCacaNiquel(10);
        assertEquals(250, a.calcularPremio(SimbolosCacaNiquel.SETE));
        assertEquals(100, a.calcularPremio(SimbolosCacaNiquel.DIAMANTE));
        assertEquals(20, a.calcularPremio(SimbolosCacaNiquel.CEREJA));
        assertEquals(0, a.calcularPremio(SimbolosCacaNiquel.NENHUM));
    }

    @Test
    void palpiteDeCorPagaOMultiplicadorQuandoGanha() throws ApostaInvalidaException {
        ApostaPalpite a = new ApostaPalpite(10, PalpiteFixoRoleta.VERMELHO);
        assertEquals(20, a.calcularPremio(3));
    }

    @Test
    void palpitePerdedorNaoPagaNada() throws ApostaInvalidaException {
        ApostaPalpite a = new ApostaPalpite(10, PalpiteFixoRoleta.VERMELHO);
        assertEquals(0, a.calcularPremio(2));
        assertEquals(0, a.calcularPremio(0));
    }

    @Test
    void palpiteDeNumeroPagaMultiplicadorDoPalpite() throws ApostaInvalidaException {
        PalpiteNumRoleta p = new PalpiteNumRoleta(17);
        ApostaPalpite a = new ApostaPalpite(10, p);
        assertEquals(10 * p.getMultiplicador(), a.calcularPremio(17));
        assertEquals(0, a.calcularPremio(18));
    }

    @Test
    void palpiteDeDadosIgualASetePagaQuatroVezes() throws ApostaInvalidaException {
        ApostaPalpite a = new ApostaPalpite(25, PalpiteDados.IGUAL_A_7);
        assertEquals(100, a.calcularPremio(7));
        assertEquals(0, a.calcularPremio(8));
    }
}
