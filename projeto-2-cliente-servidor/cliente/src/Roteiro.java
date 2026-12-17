

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.Calendar;
import java.util.Formatter;

// Monta o texto do guia de uma capital (no idioma escolhido) e exporta para arquivo texto (TP16).
public class Roteiro {

    public static String texto(GuiaTuristico g) {
        InfoCapital c = g.info_cidade;
        InfoVoo v = g.info_voo;
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(c.nome.toUpperCase()).append(" ===\n\n");
        linha(sb, "campo.pais", c.pais);
        linha(sb, "campo.idioma", c.idioma);
        linha(sb, "campo.fuso", fuso(c.fuso));
        linha(sb, "campo.moeda", moeda(c));
        linha(sb, "campo.tomada", tomada(c));
        sb.append("\n").append(Idioma.texto("campo.atracoes")).append(":\n");
        if (c.atracoes.length == 0)
            sb.append("  -\n");
        for (int i = 0; i < c.atracoes.length; i++)
            sb.append("  ").append(i + 1).append(". ").append(c.atracoes[i]).append("\n");
        sb.append("\n--- ").append(Idioma.texto("campo.voo").toUpperCase()).append(" ---\n");
        linha(sb, "campo.partida", v.aeroporto_partida);
        linha(sb, "campo.chegada", v.aeroporto_chegada);
        linha(sb, "campo.duracao", duracao(v.tempo_voo));
        linha(sb, "campo.passagem", Idioma.dinheiro(v.preco_passagem, 2));
        return sb.toString();
    }

    // Grava o roteiro em "roteiro_<capital>.txt" e devolve o caminho completo do arquivo.
    public static String exportar(GuiaTuristico g) throws IOException {
        // nome do arquivo sem acentos nem simbolos (a capital pode ter sido digitada pelo usuario):
        // "Nova Délhi" -> roteiro_Nova_Delhi.txt. O conteudo do arquivo continua com acentos.
        String base = Normalizer.normalize(g.info_cidade.nome, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "").replaceAll("[^A-Za-z0-9]+", "_");
        String nomeArquivo = "roteiro_" + base + ".txt";
        try (Formatter output = new Formatter(nomeArquivo, "UTF-8")) {
            output.format("%s%n", Idioma.texto("roteiro.cabecalho"));
            output.format("%s: %s%n%n", Idioma.texto("roteiro.gerado"), Idioma.dataHora(Calendar.getInstance().getTime()));
            for (String linha : texto(g).split("\n"))
                output.format("%s%n", linha);
        }
        return new File(nomeArquivo).getAbsolutePath();
    }

    // ex.: 9 -> "UTC+9", -3 -> "UTC-3", 5.5 -> "UTC+5:30"
    public static String fuso(double fuso) {
        int minutos = (int) Math.round(Math.abs(fuso) * 60);
        String texto = "UTC" + (fuso < 0 ? "-" : "+") + (minutos / 60);
        if (minutos % 60 != 0)
            texto += String.format(":%02d", minutos % 60);
        return texto;
    }

    public static String moeda(InfoCapital c) {
        return c.moeda.nome + "  (1 " + c.moeda.nome + " = " + Idioma.dinheiro(c.moeda.conversao, 4) + ")";
    }

    public static String tomada(InfoCapital c) {
        return c.tomada.tipo + " - " + c.tomada.tensao + " V";
    }

    public static String duracao(double horas) {
        return String.format(Idioma.locale, "%.1f %s", horas, Idioma.texto("campo.horas"));
    }

    private static void linha(StringBuilder sb, String chave, String valor) {
        sb.append(Idioma.texto(chave)).append(": ").append(valor).append("\n");
    }
}
