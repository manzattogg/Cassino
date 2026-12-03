package src.main.java.excecoes;

// lançada quando não é possível gravar os dados dos jogadores no arquivo
public class PersistenciaException extends Exception {
    public PersistenciaException(String message, Throwable causa) {
        super(message, causa);
    }
}
