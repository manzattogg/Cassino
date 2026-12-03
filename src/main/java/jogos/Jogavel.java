package src.main.java.jogos;

import src.main.java.apostas.Aposta;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.modelos.Jogador;

// A é o tipo de aposta aceito pelo jogo: o compilador impede passar a aposta de outro jogo
public interface Jogavel<A extends Aposta<?>> {

    public void iniciarJogo(Jogador jogador, A aposta) throws FichasInsuficientesException, ApostaInvalidaException;
}