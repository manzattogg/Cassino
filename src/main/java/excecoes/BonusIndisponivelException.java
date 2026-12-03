package src.main.java.excecoes;

// lançada quando o jogador tenta resgatar o bônus diário sem cumprir as condições
public class BonusIndisponivelException extends Exception {
    public BonusIndisponivelException(String message) {
        super(message);
    }
}
