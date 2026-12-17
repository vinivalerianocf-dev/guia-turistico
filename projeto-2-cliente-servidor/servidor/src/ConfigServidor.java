
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Formatter;
import java.util.Scanner;

// Configuracao do servidor em arquivo texto (TP16: leitura com Scanner, escrita com Formatter).
// Formato: uma linha "chave=valor" por configuracao.
public class ConfigServidor {
    public static final String ARQUIVO = "config_servidor.txt";

    public static int porta = 4000;
    public static String url = "jdbc:mysql://localhost:3306/guia_turistico";
    public static String usuario = "root";
    public static String senha = "";
    public static String senhaAdmin = "admin123"; // [ADMIN] senha inicial da conta 'admin' (ver banco/schema.sql)

    public static void carregar() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            salvar();
            System.out.println("Criado " + ARQUIVO + " com valores padrao. Confira usuario e senha do MySQL.");
            return;
        }
        try (Scanner input = new Scanner(arquivo)) {
            while (input.hasNextLine()) {
                String linha = input.nextLine().trim();
                if (linha.isEmpty() || linha.startsWith("#"))
                    continue;
                String[] partes = linha.split("=", 2);
                if (partes.length < 2)
                    continue;
                String chave = partes[0].trim();
                String valor = partes[1].trim();
                switch (chave) {
                    case "porta":
                        porta = Integer.parseInt(valor);
                        break;
                    case "url":
                        url = valor;
                        break;
                    case "usuario":
                        usuario = valor;
                        break;
                    case "senha":
                        senha = valor;
                        break;
                    case "senha_admin":
                        senhaAdmin = valor;
                        break;
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Erro ao abrir " + ARQUIVO);
        }
    }

    public static void salvar() {
        try (Formatter output = new Formatter(ARQUIVO)) {
            output.format("# Configuracao do servidor do Guia Turistico%n");
            output.format("porta=%d%n", porta);
            output.format("url=%s%n", url);
            output.format("usuario=%s%n", usuario);
            output.format("senha=%s%n", senha);
            output.format("# senha inicial da conta 'admin' (Modo Administrador)%n");
            output.format("senha_admin=%s%n", senhaAdmin);
        } catch (FileNotFoundException e) {
            System.err.println("Erro ao criar " + ARQUIVO);
        }
    }
}
