public class InfoCapital {

    String nome;
    String idioma;
    Moeda moeda;
    String atracoes[] = new String[5];
    int fuso;
    Tomada tomada;

    InfoCapital(String n, String i, Moeda m, String[] at, int f, Tomada t) {
        nome = n;
        idioma = i;
        moeda = m;
        atracoes = at;
        fuso = f;
        tomada = t;
    }

    void PrintInfoCapital() {
        System.out.println("CIDADE: " + nome);
        System.out.println("IDIOMA: " + idioma);
        System.out.println("ESPECIFICACOES DA MOEDA: " + moeda.nome + "\t" + moeda.conversao + "R$");
        System.out.println("FUSO-HORARIO: " + fuso);
        System.out.println("ESPECIFICACOES DA TOMADA: " + tomada.tipoTomada + "\t" + tomada.tensao + "V");
        System.out.println("\nPONTOS TURISTICOS:\n");
        for (int i = 0; i < 5; i++) {
            System.out.println(atracoes[i] + "\n");
        }
    }

    String getInfoFormatada() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(nome.toUpperCase()).append(" ===\n\n");
        sb.append("Idioma:       ").append(idioma).append("\n");
        sb.append("Fuso horario: UTC").append(fuso >= 0 ? "+" : "").append(fuso).append("\n");
        sb.append("Moeda:        ").append(moeda.nome)
                .append("  (1 ").append(moeda.nome).append(" = R$ ")
                .append(String.format("%.2f", moeda.conversao)).append(")\n");
        sb.append("Tomada:       Tipo ").append(tomada.tipoTomada)
                .append(" - ").append(tomada.tensao).append("V\n");
        sb.append("\nPontos turisticos:\n");
        for (int i = 0; i < atracoes.length; i++) {
            sb.append("  ").append(i + 1).append(". ").append(atracoes[i]).append("\n");
        }
        return sb.toString();
    }
}
