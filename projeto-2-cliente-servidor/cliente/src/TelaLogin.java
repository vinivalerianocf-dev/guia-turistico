

import javax.swing.*;
import java.awt.*;

// Dialogos de login e de cadastro (TP12: JDialog modal; TP14: JPasswordField).
// Layout feito a mao (GridBagLayout), sem gerador grafico do NetBeans.
public class TelaLogin {
    private static Usuario usuarioLogado;
    private static boolean reabrir;

    // Mostra o login e so retorna quando o dialogo fecha: o usuario logado, ou null se desistiu.
    public static Usuario mostrar() {
        usuarioLogado = null;
        reabrir = false;

        //1 criar o dialogo (modal: trava o programa ate fechar)
        JDialog dialogo = new JDialog((Frame) null, Idioma.texto("login.titulo"), true);

        //2 criar widgets
        JLabel titulo = new JLabel(Idioma.texto("app.titulo"));
        titulo.setFont(new Font("Garamond", Font.PLAIN, 36));
        titulo.setForeground(JanelaPrincipal.AZUL);
        JLabel lbUsuario = new JLabel(Idioma.texto("login.usuario"));
        JTextField campoUsuario = new JTextField(15);
        JLabel lbSenha = new JLabel(Idioma.texto("login.senha"));
        JPasswordField campoSenha = new JPasswordField(15);
        JButton botaoEntrar = new JButton(Idioma.texto("login.entrar"));
        JButton botaoCadastrar = new JButton(Idioma.texto("login.cadastrar"));
        JLabel lbIdioma = new JLabel(Idioma.texto("login.idioma"));
        JComboBox<String> comboIdioma = new JComboBox<>(Idioma.NOMES);
        for (int i = 0; i < Idioma.CODIGOS.length; i++)
            if (Idioma.CODIGOS[i].equals(Idioma.codigo))
                comboIdioma.setSelectedIndex(i);

        //3-4 layout
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        painel.add(titulo, c);
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1; painel.add(lbUsuario, c);
        c.gridx = 1; painel.add(campoUsuario, c);
        c.gridx = 0; c.gridy = 2; painel.add(lbSenha, c);
        c.gridx = 1; painel.add(campoSenha, c);
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.add(botaoEntrar);
        botoes.add(botaoCadastrar);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; painel.add(botoes, c);
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 4; painel.add(lbIdioma, c);
        c.gridx = 1; painel.add(comboIdioma, c);
        dialogo.setContentPane(painel);
        dialogo.getRootPane().setDefaultButton(botaoEntrar); // Enter = Entrar

        //5 listeners
        botaoEntrar.addActionListener(e -> {
            String login = campoUsuario.getText().trim();
            String senha = new String(campoSenha.getPassword());
            if (login.isEmpty() || senha.isEmpty()) {
                erro(dialogo, "erro.campos.vazios");
                return;
            }
            Resposta resp = Conexao.enviar(new Requisicao(Requisicao.LOGIN, login, senha));
            if (resp.ok) {
                usuarioLogado = (Usuario) resp.dados;
                dialogo.dispose();
            } else {
                erro(dialogo, resp.erro);
                campoSenha.setText("");
            }
        });
        botaoCadastrar.addActionListener(e -> mostrarCadastro(dialogo, campoUsuario));
        comboIdioma.addActionListener(e -> {
            String escolhido = Idioma.CODIGOS[comboIdioma.getSelectedIndex()];
            if (!escolhido.equals(Idioma.codigo)) {
                Idioma.carregar(escolhido);
                ConfigCliente.idioma = escolhido;
                ConfigCliente.salvar();
                reabrir = true;          // fecha e abre de novo, ja no novo idioma
                dialogo.dispose();
            }
        });

        //6 size
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(null);
        //7 comportamento ao fechar
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        //8 visivel (bloqueia aqui ate o dialogo fechar)
        dialogo.setVisible(true);

        if (reabrir)
            return mostrar();
        return usuarioLogado;
    }

    private static void mostrarCadastro(JDialog dono, JTextField campoUsuarioLogin) {
        //1 dialogo modal, filho do login
        JDialog dialogo = new JDialog(dono, Idioma.texto("cadastro.titulo"), true);

        //2 widgets
        JTextField campoNome = new JTextField(18);
        JTextField campoUsuario = new JTextField(18);
        JPasswordField campoSenha = new JPasswordField(18);
        JPasswordField campoConfirma = new JPasswordField(18);
        JButton botaoSalvar = new JButton(Idioma.texto("cadastro.salvar"));

        //3-4 layout
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] rotulos = { "cadastro.nome", "cadastro.usuario", "cadastro.senha", "cadastro.confirmar" };
        JComponent[] campos = { campoNome, campoUsuario, campoSenha, campoConfirma };
        for (int i = 0; i < rotulos.length; i++) {
            c.gridx = 0; c.gridy = i; painel.add(new JLabel(Idioma.texto(rotulos[i])), c);
            c.gridx = 1; painel.add(campos[i], c);
        }
        c.gridx = 0; c.gridy = rotulos.length; c.gridwidth = 2;
        painel.add(botaoSalvar, c);
        dialogo.setContentPane(painel);
        dialogo.getRootPane().setDefaultButton(botaoSalvar);

        //5 listeners
        botaoSalvar.addActionListener(e -> {
            String nome = campoNome.getText().trim();
            String login = campoUsuario.getText().trim();
            String senha = new String(campoSenha.getPassword());
            String confirma = new String(campoConfirma.getPassword());
            if (nome.isEmpty() || login.isEmpty() || senha.isEmpty()) {
                erro(dialogo, "erro.campos.vazios");
                return;
            }
            if (senha.length() < 4) {
                erro(dialogo, "erro.senha.curta");
                return;
            }
            if (!senha.equals(confirma)) {
                erro(dialogo, "erro.senha.diferente");
                return;
            }
            Resposta resp = Conexao.enviar(new Requisicao(Requisicao.CADASTRAR, nome, login, senha));
            if (resp.ok) {
                JOptionPane.showMessageDialog(dialogo, Idioma.texto("cadastro.sucesso"),
                        Idioma.texto("cadastro.titulo"), JOptionPane.INFORMATION_MESSAGE);
                campoUsuarioLogin.setText(login);
                dialogo.dispose();
            } else {
                erro(dialogo, resp.erro);
            }
        });

        //6 size
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(dono);
        //7 fechar
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        //8 visivel
        dialogo.setVisible(true);
    }

    private static void erro(Component pai, String chave) {
        JOptionPane.showMessageDialog(pai, Idioma.texto(chave), Idioma.texto("erro.titulo"), JOptionPane.ERROR_MESSAGE);
    }
}
