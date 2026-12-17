

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;

// Aplicativo do SERVIDOR: aceita clientes e atende cada um numa Thread.
public class Servidor {
    public static final String ARQUIVO_CHAVE = "chave.simetrica";

    public static void main(String[] args) {
        System.out.println("*** SERVIDOR GUIA TURISTICO ***");
        ConfigServidor.carregar();
        prepararChave();
        testarBanco();

        try (ServerSocket servidor = new ServerSocket(ConfigServidor.porta)) {
            Log.registrar("Servidor iniciado na porta " + ConfigServidor.porta + ". Aguardando clientes...");
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(() -> AtendimentoCliente.atender(cliente)).start();
            }
        } catch (IOException e) {
            Log.registrar("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }

    // A chave AES e gerada uma unica vez. Se o arquivo for apagado, as senhas ja
    // cadastradas deixam de conferir (ficaram cifradas com a chave antiga).
    private static void prepararChave() {
        File arquivo = new File(ARQUIVO_CHAVE);
        if (arquivo.exists())
            return;
        try {
            new CryptoAES().geraChave(arquivo);
            Log.registrar("Chave AES gerada em " + ARQUIVO_CHAVE);
        } catch (Exception e) {
            Log.registrar("Erro ao gerar a chave AES: " + e.getMessage());
        }
    }

    // [ADMIN] Define a senha inicial do administrador, se o banco/schema.sql acabou de criar a conta.
    private static void prepararAdmin(Connection conn) {
        try {
            if (RepositorioUsuarios.prepararAdmin(conn) > 0)
                Log.registrar("Senha inicial do administrador definida (senha_admin do " + ConfigServidor.ARQUIVO + ")");
        } catch (Exception e) {
            Log.registrar("ATENCAO: Modo Administrador indisponivel. Rode o script banco/schema.sql (" + e.getMessage() + ")");
        }
    }

    private static void testarBanco() {
        try (Connection conn = ConexaoBD.conectar()) {
            Log.registrar("Conectado ao MySQL: " + ConfigServidor.url);
            prepararAdmin(conn);
        } catch (Exception e) {
            Log.registrar("ATENCAO: sem conexao com o MySQL (" + e.getMessage() + "). Confira " + ConfigServidor.ARQUIVO);
        }
    }
}
