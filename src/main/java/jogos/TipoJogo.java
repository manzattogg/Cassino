package src.main.java.jogos;

// cada mesa tem seus próprios limites de aposta
public enum TipoJogo {
    BLACKJACK("Blackjack", 10, 2000),
    ROLETA("Roleta", 5, 5000),
    DADOS("Dados", 5, 5000),
    CACA_NIQUEL("Caça-níquel", 1, 5000);

    private final String nome;
    private final int apostaMinima;
    private final int apostaMaxima;

    TipoJogo(String nome, int apostaMinima, int apostaMaxima) {
        this.nome = nome;
        this.apostaMinima = apostaMinima;
        this.apostaMaxima = apostaMaxima;
    }

    public String getNome() {
        return nome;
    }

    public int getApostaMinima() {
        return apostaMinima;
    }

    public int getApostaMaxima() {
        return apostaMaxima;
    }

    public boolean dentroDoLimite(int valor) {
        return valor >= apostaMinima && valor <= apostaMaxima;
    }
}
