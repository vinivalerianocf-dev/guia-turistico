

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

// Socket do cliente com o servidor (bidirecional): manda uma Requisicao e espera a Resposta.
public class Conexao {
    private static Socket socket;
    private static ObjectOutputStream saida;
    private static ObjectInputStream entrada;

    public static void conectar(String ip, int porta) throws IOException {
        socket = new Socket(ip, porta);
        saida = new ObjectOutputStream(socket.getOutputStream());
        saida.flush();
        entrada = new ObjectInputStream(socket.getInputStream());
    }

    public static synchronized Resposta enviar(Requisicao req) {
        try {
            saida.writeObject(req);
            saida.flush();
            saida.reset();
            return (Resposta) entrada.readObject();
        } catch (Exception e) {
            return Resposta.falha("erro.conexao.perdida");
        }
    }

    public static void fechar() {
        try {
            if (socket != null)
                socket.close();
        } catch (IOException e) {
        }
    }
}
