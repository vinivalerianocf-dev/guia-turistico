

import javax.swing.JOptionPane;
import java.io.IOException;

// Aplicativo do CLIENTE: conecta no servidor, faz o login e abre a janela principal.
public class Cliente {
    public static void main(String[] args) {
        ConfigCliente.carregar();
        Idioma.carregar(ConfigCliente.idioma);

        try {
            Conexao.conectar(ConfigCliente.servidor, ConfigCliente.porta);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    Idioma.texto("erro.conexao") + " " + ConfigCliente.servidor + ":" + ConfigCliente.porta
                            + "\n\n" + Idioma.texto("erro.conexao.dica"),
                    Idioma.texto("erro.titulo"), JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        Usuario usuario = TelaLogin.mostrar();
        if (usuario == null) { // fechou o login sem entrar
            Conexao.fechar();
            System.exit(0);
        }
        JanelaPrincipal.abrir(usuario);
    }
}
