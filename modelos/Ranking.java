package src.main.java.modelos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Ranking {

    private List<Jogador> jogadores;

    public Ranking(List<Jogador> jogadores){
        this.jogadores = jogadores;
    }

    // do jogador com mais fichas para o com menos; a lista original não é alterada
    public List<Jogador> getJogadoresOrdenados(){
        List<Jogador> ordenados = new ArrayList<>(jogadores);
        ordenados.sort(Comparator.comparingInt(Jogador::getFichas).reversed());
        return ordenados;
    }
}
