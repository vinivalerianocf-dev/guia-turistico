

import java.io.Serializable;

public class InfoVoo implements Serializable {
    public double preco_passagem;
    public double tempo_voo; // horas, partindo de Guarulhos
    public String aeroporto_partida;
    public String aeroporto_chegada;

    public InfoVoo(double preco, double tempo, String partida, String chegada) {
        preco_passagem = preco;
        tempo_voo = tempo;
        aeroporto_partida = partida;
        aeroporto_chegada = chegada;
    }
}
