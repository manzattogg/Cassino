package src.main.java.apostas;

import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.jogos.ResultadosBlackjack;

public class ApostaBlackjack extends Aposta<ResultadosBlackjack> {
    
    public ApostaBlackjack(int valor) throws ApostaInvalidaException {
        super(valor);
    }

    public ApostaBlackjack dobrada() throws ApostaInvalidaException {
        return new ApostaBlackjack(getValor() * 2);
    }

    @Override 
    public int calcularPremio(ResultadosBlackjack resultado) throws ApostaInvalidaException {
        switch (resultado) {
            case VITORIA:
                return getValor() * 2; // dobro
            case BLACKJACK_NATURAL:
                return (int)(getValor() * 2.5); // duas vezes e meia
            case EMPATE:
                return getValor(); // valor da aposta
            case DERROTA:
                return 0; // perdeu a aposta
            default:
                throw new ApostaInvalidaException("Resultado inválido para ApostaBlackjack.");
        }
    }
}
