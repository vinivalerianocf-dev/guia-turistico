public class GuiaTuristico {

    // ATRIBUTOS:
    InfoVoo info_voo;
    InfoCapital info_cidade;

    GuiaTuristico(InfoCapital capital, InfoVoo voo) {
        info_cidade = capital;
        info_voo = voo;
    }

    // Retorna texto completo com tudo: capital + voo
    String getResumoCompleto() {
        StringBuilder sb = new StringBuilder();
        sb.append(info_cidade.getInfoFormatada());
        sb.append("\n--- VOO ---\n");
        sb.append("Partida:  ").append(info_voo.aeroporto_partida).append("\n");
        sb.append("Chegada:  ").append(info_voo.aeroporto_chegada).append("\n");
        sb.append("Duracao:  ").append(info_voo.tempo_voo).append(" horas\n");
        sb.append("Passagem: R$ ").append(String.format("%.2f", info_voo.preco_passagem)).append("\n");
        return sb.toString();
    }
}
