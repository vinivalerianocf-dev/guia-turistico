

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

// Tela "Nova capital": o usuario preenche os dados de uma capital e as coordenadas reais.
// Uma previa do mapa mostra, enquanto ele digita, onde a cidade vai aparecer.
// Layout feito a mao (GridBagLayout), sem gerador grafico do NetBeans.
public class TelaNovaCapital {
    private static final String PARTIDA = "Aeroporto de Guarulhos (GRU)";

    private static JTextField nome, pais, idioma, fuso, moeda, conversao, tomada, tensao, passagem, voo, aeroporto, lat, lon;
    private static JTextArea atracoes;
    private static PainelMapa previa;
    private static JLabel posicao;

    static JPanel criar() {
        PainelComFundo fundo = new PainelComFundo("/resources/aviao.jpg");
        JPanel tela = JanelaPrincipal.painelTransparente();

        //2 widgets
        nome = campo(); pais = campo(); idioma = campo(); fuso = campo(); moeda = campo(); conversao = campo();
        tomada = campo(); tensao = campo(); passagem = campo(); voo = campo(); aeroporto = campo(); lat = campo(); lon = campo();
        atracoes = new JTextArea(5, 22);
        atracoes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        previa = new PainelMapa("/resources/mapa.jpg", false);
        previa.setPreferredSize(new Dimension(380, 205));
        previa.setBorder(BorderFactory.createLineBorder(JanelaPrincipal.LARANJA, 2));
        posicao = JanelaPrincipal.rotulo(" ", 15);
        JButton salvar = JanelaPrincipal.botaoClaro(Idioma.texto("nova.salvar"));
        JButton limpar = JanelaPrincipal.botaoClaro(Idioma.texto("nova.limpar"));

        //3-4 layout: titulo, 2 colunas de campos (rotulo + campo), atracoes e previa do mapa
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 10, 4, 10);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4; c.weightx = 0;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto("nova.titulo"), 36), c);
        c.gridy = 1;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto("nova.instrucao"), 16), c);
        c.gridwidth = 1; c.weightx = 0;

        Object[][] linhas = {
                { "nova.nome", nome, "nova.pais", pais },
                { "nova.idioma", idioma, "nova.fuso", fuso },
                { "nova.moeda", moeda, "nova.conversao", conversao },
                { "nova.tomada", tomada, "nova.tensao", tensao },
                { "nova.passagem", passagem, "nova.voo", voo },
                { "nova.lat", lat, "nova.lon", lon } };
        int y = 2;
        for (Object[] l : linhas) {
            par(tela, c, y, 0, (String) l[0], (JComponent) l[1]);
            par(tela, c, y, 2, (String) l[2], (JComponent) l[3]);
            y++;
        }
        c.gridy = y; c.gridx = 0; c.gridwidth = 1; c.fill = GridBagConstraints.NONE;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto("nova.aeroporto"), 15), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL;
        tela.add(aeroporto, c);
        y++;

        c.gridy = y; c.gridx = 0; c.gridwidth = 2; c.fill = GridBagConstraints.NONE;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto("nova.atracoes"), 15), c);
        c.gridx = 2;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto("nova.previa"), 15), c);
        y++;
        c.gridy = y; c.gridx = 0; c.gridwidth = 2; c.weighty = 1; c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTHWEST;
        tela.add(new JScrollPane(atracoes), c);
        c.gridx = 2;
        tela.add(previa, c); // cresce junto com a janela: a posicao do ponto se recalcula
        y++;
        c.gridy = y; c.gridx = 0; c.gridwidth = 2; c.weighty = 0; c.fill = GridBagConstraints.NONE;
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.setOpaque(false);
        botoes.add(salvar);
        botoes.add(Box.createHorizontalStrut(10));
        botoes.add(limpar);
        tela.add(botoes, c);
        c.gridx = 2;
        tela.add(posicao, c);

        //5 listeners
        DocumentListener aoDigitar = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizarPrevia(); }
            public void removeUpdate(DocumentEvent e) { atualizarPrevia(); }
            public void changedUpdate(DocumentEvent e) { atualizarPrevia(); }
        };
        lat.getDocument().addDocumentListener(aoDigitar);
        lon.getDocument().addDocumentListener(aoDigitar);
        previa.addComponentListener(new ComponentAdapter() { // janela redimensionada: novo calculo
            @Override
            public void componentResized(ComponentEvent e) {
                atualizarPrevia();
            }
        });
        salvar.addActionListener(e -> salvar(tela));
        limpar.addActionListener(e -> limpar());

        fundo.add(tela);
        return fundo;
    }

    // Le lat/lon digitadas; se forem validas, move o ponto da previa e mostra o pixel calculado.
    private static void atualizarPrevia() {
        Double la = numero(lat), lo = numero(lon);
        if (la == null || lo == null || la < -90 || la > 90 || lo < -180 || lo > 180) {
            previa.limparDestaque();
            posicao.setText(" ");
            return;
        }
        previa.destacar(la, lo);
        Point p = previa.paraPixel(la, lo);
        Rectangle area = previa.areaDoMapa();
        posicao.setText(Idioma.texto("nova.posicao") + " x = " + (p.x - area.x) + " px, y = " + (p.y - area.y)
                + " px (" + area.width + " × " + area.height + ")");
    }

    private static void salvar(Component pai) {
        GuiaTuristico g = montar(pai);
        if (g == null)
            return;
        Resposta resp = Conexao.enviar(new Requisicao(Requisicao.CADASTRAR_CAPITAL, g));
        if (!resp.ok) {
            JanelaPrincipal.erro(pai, resp.erro);
            return;
        }
        JOptionPane.showMessageDialog(pai, Idioma.texto("nova.sucesso"), Idioma.texto("nova.titulo"),
                JOptionPane.INFORMATION_MESSAGE);
        JanelaPrincipal.capitalCadastrada(g.info_cidade.nome);
    }

    // Valida tudo e monta o objeto. Em caso de erro, avisa o usuario e devolve null.
    private static GuiaTuristico montar(Component pai) {
        JTextField[] obrigatorios = { nome, pais, idioma, fuso, moeda, conversao, tomada, tensao, passagem, voo, aeroporto, lat, lon };
        for (JTextField f : obrigatorios)
            if (f.getText().trim().isEmpty()) {
                JanelaPrincipal.erro(pai, "erro.campos.vazios");
                f.requestFocus();
                return null;
            }
        if (tomada.getText().trim().length() > 5)
            return falha(pai, "erro.texto.longo", "nova.tomada", tomada);

        Double vFuso = faixa(pai, fuso, "nova.fuso", -12, 14);
        Double vConv = faixa(pai, conversao, "nova.conversao", 0.000001, 1e9);
        Double vTensao = faixa(pai, tensao, "nova.tensao", 1, 400);
        Double vPassagem = faixa(pai, passagem, "nova.passagem", 0, 1e9);
        Double vVoo = faixa(pai, voo, "nova.voo", 0.1, 48);
        Double vLat = faixa(pai, lat, "nova.lat", -90, 90);
        Double vLon = faixa(pai, lon, "nova.lon", -180, 180);
        if (vFuso == null || vConv == null || vTensao == null || vPassagem == null || vVoo == null
                || vLat == null || vLon == null)
            return null;

        ArrayList<String> lista = new ArrayList<>();
        for (String linha : atracoes.getText().split("\n"))
            if (!linha.trim().isEmpty())
                lista.add(linha.trim());
        if (lista.size() > 5) {
            JanelaPrincipal.erro(pai, "erro.atracoes");
            return null;
        }

        InfoCapital capital = new InfoCapital(nome.getText().trim(), pais.getText().trim(), idioma.getText().trim(),
                new Moeda(moeda.getText().trim(), vConv), lista.toArray(new String[0]), vFuso,
                new Tomada(tomada.getText().trim().toUpperCase(), (int) Math.round(vTensao)), vLat, vLon);
        InfoVoo info = new InfoVoo(vPassagem, vVoo, PARTIDA, aeroporto.getText().trim());
        return new GuiaTuristico(capital, info);
    }

    // Numero do campo dentro de [min, max]; aceita virgula ou ponto. Se invalido, avisa e devolve null.
    private static Double faixa(Component pai, JTextField f, String chaveRotulo, double min, double max) {
        Double v = numero(f);
        if (v == null) {
            falha(pai, "erro.numero", chaveRotulo, f);
            return null;
        }
        if (v < min || v > max) {
            falha(pai, "erro.faixa", chaveRotulo, f);
            return null;
        }
        return v;
    }

    private static Double numero(JTextField f) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Mensagem de erro citando o campo (rotulo sem os dois-pontos) e coloca o cursor nele.
    private static GuiaTuristico falha(Component pai, String chaveErro, String chaveRotulo, JTextField f) {
        String rotulo = Idioma.texto(chaveRotulo).replaceAll(":\\s*$", "");
        JOptionPane.showMessageDialog(pai, Idioma.texto(chaveErro) + ":\n" + rotulo,
                Idioma.texto("erro.titulo"), JOptionPane.ERROR_MESSAGE);
        f.requestFocus();
        return null;
    }

    private static void limpar() {
        for (JTextField f : new JTextField[] { nome, pais, idioma, fuso, moeda, conversao, tomada, tensao, passagem, voo, aeroporto, lat, lon })
            f.setText("");
        atracoes.setText("");
    }

    private static JTextField campo() {
        JTextField f = new JTextField(12);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return f;
    }

    private static void par(JPanel tela, GridBagConstraints c, int y, int x, String chave, JComponent campo) {
        c.gridy = y;
        c.gridx = x;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        tela.add(JanelaPrincipal.rotulo(Idioma.texto(chave), 15), c);
        c.gridx = x + 1;
        c.weightx = 0.5; // as duas colunas de campos dividem a largura por igual
        c.fill = GridBagConstraints.HORIZONTAL;
        tela.add(campo, c);
        c.weightx = 0;
    }
}
