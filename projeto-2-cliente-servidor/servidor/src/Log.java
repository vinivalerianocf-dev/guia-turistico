

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Formatter;

// Registro das atividades do servidor no console e em arquivo texto (TP16 + datas do TP14).
// synchronized: varias threads (uma por cliente) escrevem no mesmo arquivo.
public class Log {
    public static final String ARQUIVO = "log_servidor.txt";

    public static synchronized void registrar(String mensagem) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String linha = sdf.format(Calendar.getInstance().getTime()) + " | " + mensagem;
        System.out.println(linha);
        // FileOutputStream(arquivo, true): acrescenta no fim, sem apagar o que ja existe
        try (Formatter output = new Formatter(new FileOutputStream(ARQUIVO, true))) {
            output.format("%s%n", linha);
        } catch (FileNotFoundException e) {
            System.err.println("Erro ao gravar " + ARQUIVO);
        }
    }
}
