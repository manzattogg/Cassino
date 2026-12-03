package src.main.java.modelos;

import java.util.List;

// resume o histórico de um jogador: vitórias, derrotas, empates e maior prêmio
public class Estatisticas {

    private int vitorias;
    private int derrotas;
    private int empates;
    private int maiorPremio;
    private int totalApostado;
    private int totalRecebido;

    public Estatisticas(List<RegistroJogada> historico) {
        for (RegistroJogada r : historico) {
            totalApostado += r.getAposta();
            totalRecebido += r.getPremio();
            if (r.getPremio() > r.getAposta()) {
                vitorias++;
                maiorPremio = Math.max(maiorPremio, r.getPremio());
            } else if (r.getPremio() == r.getAposta()) {
                empates++;
            } else {
                derrotas++;
            }
        }
    }

    public int getTotalJogadas() {
        return vitorias + derrotas + empates;
    }

    public int getVitorias() {
        return vitorias;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public int getEmpates() {
        return empates;
    }

    public int getMaiorPremio() {
        return maiorPremio;
    }

    // ganho (positivo) ou perda (negativo) acumulado em todas as jogadas
    public int getSaldoLiquido() {
        return totalRecebido - totalApostado;
    }

    // percentual de vitórias, de 0 a 100
    public double getTaxaVitoria() {
        int total = getTotalJogadas();
        return total == 0 ? 0 : 100.0 * vitorias / total;
    }
}
