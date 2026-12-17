public class InfoVoo {
    double preco_passagem;
    double tempo_voo; // partindo do Aeroporto de GRU
    String aeroporto_chegada;
    String aeroporto_partida = "Aeroporto de Guarulhos (GRU)";

    InfoVoo(double preco, double tempo, String chegada) {
        preco_passagem = preco;
        tempo_voo = tempo;
        aeroporto_chegada = chegada;
    }
}
