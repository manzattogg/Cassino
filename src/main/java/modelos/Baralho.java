package src.main.java.modelos;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Baralho {
 
    private final List<Carta> cartas = new ArrayList<>();

    public void iniciarBaralho() { // inicia o baralho inteiro sem os coringas
        cartas.clear();
        for (Naipe naipe : Naipe.values()) {
            for (ValorCarta valor : ValorCarta.values()) {
                this.cartas.add(new Carta(naipe, valor));
            }
        }
    }

    public int getQuantidade() {
        return cartas.size();
    }

    public List<Carta> getCartas() {
        return Collections.unmodifiableList(cartas);
    }

    public void embaralhar() {
        Collections.shuffle(this.cartas);
    }

    public Carta comprarCarta() { // verifica se o baralho está vazio, se estiver, inicia e embaralha novamente
        if (this.cartas.isEmpty()) {
            iniciarBaralho();
            embaralhar();
        }
        return this.cartas.remove(0);
    }
}
