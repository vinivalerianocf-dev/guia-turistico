
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

// Internacionalizacao (TP15): os textos da tela vem do Bundle do idioma escolhido
// (src/i18n/mensagens_<idioma>_<pais>.properties). Datas e numeros tambem seguem o
// Locale escolhido (TP14: DateFormat com Locale).
public class Idioma {
    public static final String[] CODIGOS = { "pt_BR", "en_US", "es_ES", "fr_FR", "it_IT" };
    public static final String[] NOMES = { "Português", "English", "Español", "Français", "Italiano" };

    public static String codigo;
    public static Locale locale;
    private static ResourceBundle bundle;

    public static void carregar(String cod) {
        boolean valido = false;
        for (String c : CODIGOS)
            if (c.equals(cod))
                valido = true;
        if (!valido)
            cod = "pt_BR";

        String[] partes = cod.split("_");
        locale = new Locale(partes[0], partes[1]);
        bundle = ResourceBundle.getBundle("i18n.mensagens", locale);
        codigo = cod;
    }

    public static String texto(String chave) {
        return bundle.getString(chave);
    }

    // ex.: "sábado, 28 de novembro de 2026"
    public static String dataCompleta(Date data) {
        return DateFormat.getDateInstance(DateFormat.FULL, locale).format(data);
    }

    // ex.: "28 de novembro de 2026 18:30"
    public static String dataHora(Date data) {
        return DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT, locale).format(data);
    }

    public static String hora(Date data) {
        return DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(data);
    }

    public static String dinheiro(double valor, int casas) {
        return String.format(locale, "R$ %,." + casas + "f", valor);
    }
}
