

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Formatter;
import java.util.Scanner;

// Configuracao do cliente em arquivo texto (TP16: leitura com Scanner, escrita com Formatter).
// Guarda o endereco do servidor e o idioma escolhido (que fica salvo para a proxima vez).
public class ConfigCliente {
    public static final String ARQUIVO = "config_cliente.txt";

    public static String servidor = "127.0.0.1";
    public static int porta = 4000;
    public static String idioma = "pt_BR";

    public static void carregar() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            salvar();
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
                    case "servidor":
                        servidor = valor;
                        break;
                    case "porta":
                        porta = Integer.parseInt(valor);
                        break;
                    case "idioma":
                        idioma = valor;
                        break;
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Erro ao abrir " + ARQUIVO);
        }
    }

    public static void salvar() {
        try (Formatter output = new Formatter(ARQUIVO)) {
            output.format("# Configuracao do cliente do Guia Turistico%n");
            output.format("# servidor: IP da maquina onde o Servidor esta rodando%n");
            output.format("servidor=%s%n", servidor);
            output.format("porta=%d%n", porta);
            output.format("# idioma: pt_BR, en_US, es_ES, fr_FR ou it_IT%n");
            output.format("idioma=%s%n", idioma);
        } catch (FileNotFoundException e) {
            System.err.println("Erro ao gravar " + ARQUIVO);
        }
    }
}
