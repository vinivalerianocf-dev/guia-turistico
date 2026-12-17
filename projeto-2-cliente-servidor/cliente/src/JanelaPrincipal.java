

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

// Janela principal do cliente. Tudo feito a mao (sem gerador grafico do NetBeans):
// menu (JMenu), painel lateral, e as telas trocadas por CardLayout.
public class JanelaPrincipal {
    public static final Color AZUL = Color.decode("#01044A");
    public static final Color LARANJA = Color.decode("#B55100");
    public static final Color AZUL_CLARO = Color.decode("#CFE3FF");
    private static final int FUSO_BRASILIA = -3;

    private static JFrame frame;
    private static CardLayout cards;
    private static JPanel painelPrincipal;
    private static PainelMapa mapa;
    private static Usuario usuario;
    private static ArrayList<GuiaTuristico> capitais; // vem do servidor; recarregada apos cadastrar uma capital

    public static void abrir(Usuario u) {
        abrir(u, "inicio", null, null);
    }

    // card: tela a mostrar ao abrir; destaque: nome de uma capital a destacar no mapa (ou null);
    // posicao: tamanho/posicao da janela anterior, para reconstruir a janela sem ela "pular".
    @SuppressWarnings("unchecked")
    private static void abrir(Usuario u, String card, String destaque, Rectangle posicao) {
        usuario = u;
        if (capitais == null) {
            Resposta resp = Conexao.enviar(new Requisicao(Requisicao.LISTAR_CAPITAIS));
            if (!resp.ok) {
                erro(null, resp.erro);
                System.exit(1);
            }
            capitais = (ArrayList<GuiaTuristico>) resp.dados;
        }

        //1 criar Frame
        frame = new JFrame(Idioma.texto("app.titulo")
                + (usuario.admin ? " - " + Idioma.texto("admin.modo") : "")); // [ADMIN]

        //2 criar widgets (cada tela tem seu metodo)
        cards = new CardLayout();
        painelPrincipal = new JPanel(cards);
        painelPrincipal.add(criarTelaInicio(), "inicio");
        painelPrincipal.add(criarTelaBusca(), "busca");
        painelPrincipal.add(criarTelaLista(), "lista");
        painelPrincipal.add(criarTelaTodas(), "todas");
        painelPrincipal.add(criarTelaMapa(), "mapa");
        if (usuario.admin) // [ADMIN] usuario comum nem recebe a tela de cadastro
            painelPrincipal.add(TelaNovaCapital.criar(), "nova");

        //3-4 layout
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(criarTitulo(), BorderLayout.NORTH);
        layout.add(criarLateral(), BorderLayout.WEST);
        layout.add(painelPrincipal, BorderLayout.CENTER);
        frame.setJMenuBar(criarMenu());
        frame.add(layout);

        //5 listeners: ficam dentro de cada criarXxx()

        //6 size (janela redimensionavel: o mapa se recalcula sozinho)
        frame.setMinimumSize(new Dimension(1000, 760));
        if (posicao != null) {
            frame.setBounds(posicao);
        } else {
            frame.setSize(1000, 800);
            frame.setLocationRelativeTo(null);
        }
        //7 comportamento ao fechar
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //8 visivel
        frame.setVisible(true);

        cards.show(painelPrincipal, card);
        if (destaque != null)
            mapa.destacarCidade(destaque);
    }

    // Chamado pela tela Nova capital depois que o servidor gravou a capital:
    // busca a lista de novo e reconstroi a janela ja mostrando a cidade no mapa.
    static void capitalCadastrada(String nome) {
        Rectangle posicao = frame.getBounds();
        capitais = null;
        frame.dispose();
        abrir(usuario, "mapa", nome, posicao);
    }

    // [NOVO - ADMIN] Remover capital: pede confirmacao, o servidor apaga do MySQL (capital + atracoes)
    // e a janela e reconstruida com a lista recarregada do banco, como no cadastro.
    private static void remover(String nome) {
        int ok = JOptionPane.showConfirmDialog(frame, Idioma.texto("remover.confirmar") + "\n" + nome,
                Idioma.texto("nav.remover"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION)
            return;
        Resposta resp = Conexao.enviar(new Requisicao(Requisicao.REMOVER_CAPITAL, nome));
        if (!resp.ok) {
            erro(frame, resp.erro);
            if (!"erro.capital.nao.encontrada".equals(resp.erro))
                return; // se outro admin ja removeu, recarrega mesmo assim
        } else {
            JOptionPane.showMessageDialog(frame, Idioma.texto("remover.sucesso") + "\n" + nome,
                    Idioma.texto("nav.remover"), JOptionPane.INFORMATION_MESSAGE);
        }
        Rectangle posicao = frame.getBounds();
        capitais = null;
        frame.dispose();
        abrir(usuario, "mapa", null, posicao);
    }

    // [NOVO - ADMIN] Escolher na lista qual capital remover (menu Administrador / botao lateral).
    private static void removerEscolhendo() {
        if (capitais.isEmpty())
            return;
        String[] nomes = new String[capitais.size()];
        for (int i = 0; i < nomes.length; i++)
            nomes[i] = capitais.get(i).info_cidade.nome;
        Object escolha = JOptionPane.showInputDialog(frame, Idioma.texto("remover.escolha"),
                Idioma.texto("nav.remover"), JOptionPane.QUESTION_MESSAGE, null, nomes, nomes[0]);
        if (escolha != null)
            remover((String) escolha);
    }

    // Telas do painel lateral. [ADMIN] Nova capital e Remover capital so aparecem para o administrador.
    // "#remover" nao e um card: abre a escolha da capital a remover.
    private static String[][] telas() {
        String[][] comuns = { { "nav.inicio", "inicio" }, { "nav.busca", "busca" }, { "nav.lista", "lista" },
                { "nav.todas", "todas" }, { "nav.mapa", "mapa" } };
        if (!usuario.admin)
            return comuns;
        String[][] todas = new String[comuns.length + 2][];
        System.arraycopy(comuns, 0, todas, 0, comuns.length);
        todas[comuns.length] = new String[] { "nav.nova", "nova" };
        todas[comuns.length + 1] = new String[] { "nav.remover", "#remover" };
        return todas;
    }

    private static void irPara(String card) {
        if (card.equals("#remover"))
            removerEscolhendo();
        else
            cards.show(painelPrincipal, card);
    }

    // ---------------------------------------------------------------- menu (TP12)

    private static JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu arquivo = new JMenu(Idioma.texto("menu.arquivo"));
        JMenuItem exportar = new JMenuItem(Idioma.texto("menu.arquivo.exportar"));
        JMenuItem sair = new JMenuItem(Idioma.texto("menu.arquivo.sair"));
        arquivo.add(exportar);
        arquivo.addSeparator();
        arquivo.add(sair);
        exportar.addActionListener(e -> exportarEscolhendo());
        sair.addActionListener(e -> sair());

        JMenu exibir = new JMenu(Idioma.texto("menu.exibir"));
        JMenu admin = new JMenu(Idioma.texto("menu.admin")); // [ADMIN] menu so do administrador
        for (String[] t : telas()) {
            JMenuItem item = new JMenuItem(Idioma.texto(t[0]));
            item.addActionListener(e -> irPara(t[1]));
            if (t[1].equals("nova") || t[1].equals("#remover"))
                admin.add(item);
            else
                exibir.add(item);
        }

        JMenu idioma = new JMenu(Idioma.texto("menu.idioma"));
        ButtonGroup grupo = new ButtonGroup(); // so um idioma marcado por vez
        for (int i = 0; i < Idioma.CODIGOS.length; i++) {
            String codigo = Idioma.CODIGOS[i];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(Idioma.NOMES[i], codigo.equals(Idioma.codigo));
            item.addActionListener(e -> trocarIdioma(codigo));
            grupo.add(item);
            idioma.add(item);
        }

        JMenu ajuda = new JMenu(Idioma.texto("menu.ajuda"));
        JMenuItem sobre = new JMenuItem(Idioma.texto("menu.ajuda.sobre"));
        sobre.addActionListener(e -> JOptionPane.showMessageDialog(frame, Idioma.texto("sobre.texto"),
                Idioma.texto("sobre.titulo"), JOptionPane.INFORMATION_MESSAGE));
        ajuda.add(sobre);

        barra.add(arquivo);
        barra.add(exibir);
        if (usuario.admin)
            barra.add(admin);
        barra.add(idioma);
        barra.add(ajuda);
        return barra;
    }

    // Recarrega o Bundle do novo idioma, salva a escolha no config e reconstroi a janela.
    private static void trocarIdioma(String codigo) {
        if (codigo.equals(Idioma.codigo))
            return;
        Idioma.carregar(codigo);
        ConfigCliente.idioma = codigo;
        ConfigCliente.salvar();
        Rectangle posicao = frame.getBounds();
        frame.dispose();
        abrir(usuario, "inicio", null, posicao);
    }

    private static void sair() {
        Conexao.fechar();
        System.exit(0);
    }

    // ---------------------------------------------------------------- moldura

    private static JPanel criarTitulo() {
        JPanel titulo = new JPanel();
        JLabel texto = new JLabel(Idioma.texto("app.titulo"));
        texto.setFont(new Font("Garamond", Font.PLAIN, 60));
        texto.setForeground(Color.white);
        titulo.setBackground(AZUL);
        titulo.setBorder(BorderFactory.createMatteBorder(0, 0, 5, 0, LARANJA));
        titulo.add(texto);
        return titulo;
    }

    private static JPanel criarLateral() {
        JPanel lateral = new JPanel(new GridBagLayout());
        lateral.setBackground(AZUL);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 10, 5, 10);
        c.gridx = 0;
        c.anchor = GridBagConstraints.PAGE_START;
        String[][] telas = telas();
        for (int i = 0; i < telas.length; i++) {
            String card = telas[i][1];
            JButton botao = botaoLateral(Idioma.texto(telas[i][0]));
            botao.addActionListener(e -> irPara(card));
            c.gridy = i;
            c.weighty = (i == telas.length - 1) ? 1 : 0; // empurra o "Sair" para baixo
            lateral.add(botao, c);
        }
        JButton sair = botaoLateral(Idioma.texto("nav.sair"));
        sair.addActionListener(e -> sair());
        c.gridy = telas.length;
        c.weighty = 0;
        c.anchor = GridBagConstraints.PAGE_END;
        lateral.add(sair, c);
        return lateral;
    }

    private static JButton botaoLateral(String texto) {
        JButton botao = new JButton(texto);
        botao.setForeground(Color.white);
        botao.setContentAreaFilled(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setOpaque(false);
        return botao;
    }

    // ---------------------------------------------------------------- tela Inicio (datas: TP14)

    private static JPanel criarTelaInicio() {
        PainelComFundo fundo = new PainelComFundo("/resources/aviao.jpg");
        JPanel tela = painelTransparente();

        Calendar agora = Calendar.getInstance();
        int hora = agora.get(Calendar.HOUR_OF_DAY);
        String saudacao;
        if (hora >= 5 && hora < 12)
            saudacao = Idioma.texto("inicio.bomdia");
        else if (hora >= 12 && hora < 18)
            saudacao = Idioma.texto("inicio.boatarde");
        else
            saudacao = Idioma.texto("inicio.boanoite");

        String acesso = usuario.ultimoAcesso == null
                ? Idioma.texto("inicio.primeiro.acesso")
                : Idioma.texto("inicio.ultimo.acesso") + " " + Idioma.dataHora(usuario.ultimoAcesso) + ".";

        GridBagConstraints c = restricoes();
        tela.add(rotulo(saudacao + ", " + usuario.nome + "!", 40), c);
        c.gridy++;
        tela.add(rotulo(Idioma.texto("inicio.hoje") + " " + Idioma.dataCompleta(agora.getTime()) + ".", 20), c);
        c.gridy++;
        tela.add(rotulo(acesso, 20), c);
        c.gridy++;
        tela.add(rotulo(Idioma.texto("inicio.capitais") + " " + capitais.size() + ".", 20), c);
        c.gridy++;
        if (usuario.admin) { // [ADMIN]
            tela.add(rotulo(Idioma.texto("inicio.admin"), 20), c);
            c.gridy++;
        }
        c.weighty = 1;
        tela.add(rotulo(Idioma.texto("inicio.instrucao"), 20), c);

        fundo.add(tela);
        return fundo;
    }

    // ---------------------------------------------------------------- tela Busca (pergunta ao servidor)

    private static JPanel criarTelaBusca() {
        PainelComFundo fundo = new PainelComFundo("/resources/aviao.jpg");
        JPanel tela = painelTransparente();

        JTextField campo = new JTextField(25);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JButton buscar = botaoClaro(Idioma.texto("busca.botao"));

        GridBagConstraints c = restricoes();
        tela.add(rotulo(Idioma.texto("nav.busca"), 40), c);
        c.gridy++;
        tela.add(rotulo(Idioma.texto("busca.digite"), 20), c);
        c.gridy++;
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linha.setOpaque(false);
        linha.add(campo);
        linha.add(Box.createHorizontalStrut(10));
        linha.add(buscar);
        c.weighty = 1;
        tela.add(linha, c);

        buscar.addActionListener(e -> {
            String texto = campo.getText().trim();
            if (texto.isEmpty()) {
                erro(frame, "erro.campos.vazios");
                return;
            }
            Resposta resp = Conexao.enviar(new Requisicao(Requisicao.PESQUISAR, texto));
            if (resp.ok)
                mostrarGuia((GuiaTuristico) resp.dados);
            else
                erro(frame, resp.erro);
        });
        campo.addActionListener(e -> buscar.doClick()); // Enter no campo = Buscar

        fundo.add(tela);
        return fundo;
    }

    // ---------------------------------------------------------------- tela Lista (JComboBox + calculadora)

    private static GuiaTuristico selecionada;

    private static JPanel criarTelaLista() {
        PainelComFundo fundo = new PainelComFundo("/resources/aviao.jpg");
        JPanel tela = painelTransparente();
        selecionada = null;

        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(Idioma.texto("lista.selecione"));
        for (GuiaTuristico g : capitais)
            combo.addItem(g.info_cidade.nome);

        String[] chaves = { "campo.pais", "campo.idioma", "campo.fuso", "campo.hora.local", "campo.moeda", "campo.tomada",
                "campo.passagem", "campo.voo", "campo.atracoes" };
        JLabel[] valores = new JLabel[chaves.length];
        JPanel detalhes = new JPanel(new GridBagLayout());
        detalhes.setOpaque(false);
        GridBagConstraints d = new GridBagConstraints();
        d.insets = new Insets(3, 0, 3, 15);
        d.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < chaves.length; i++) {
            d.gridx = 0; d.gridy = i; d.weightx = 0;
            detalhes.add(rotulo(Idioma.texto(chaves[i]) + ":", 18), d);
            valores[i] = rotulo("-", 18);
            d.gridx = 1; d.weightx = 1;
            detalhes.add(valores[i], d);
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        Calendar sugestao = Calendar.getInstance();
        sugestao.add(Calendar.DAY_OF_MONTH, 7);
        sugestao.set(Calendar.HOUR_OF_DAY, 9);
        sugestao.set(Calendar.MINUTE, 0);
        JTextField campoPartida = new JTextField(formato.format(sugestao.getTime()), 14);
        JButton calcular = botaoClaro(Idioma.texto("viagem.calcular"));
        JLabel chegada = rotulo(" ", 18);
        JButton exportar = botaoClaro(Idioma.texto("lista.exportar"));

        GridBagConstraints c = restricoes();
        tela.add(rotulo(Idioma.texto("nav.lista"), 40), c);
        c.gridy++;
        tela.add(combo, c);
        c.gridy++;
        tela.add(detalhes, c);
        c.gridy++;
        tela.add(rotulo(Idioma.texto("viagem.titulo"), 26), c);
        c.gridy++;
        tela.add(rotulo(Idioma.texto("viagem.partida"), 16), c);
        c.gridy++;
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linha.setOpaque(false);
        linha.add(campoPartida);
        linha.add(Box.createHorizontalStrut(10));
        linha.add(calcular);
        tela.add(linha, c);
        c.gridy++;
        tela.add(chegada, c);
        c.gridy++;
        c.weighty = 1;
        tela.add(exportar, c);

        combo.addActionListener(e -> {
            int i = combo.getSelectedIndex();
            chegada.setText(" ");
            if (i <= 0) {
                selecionada = null;
                for (JLabel v : valores)
                    v.setText("-");
                return;
            }
            selecionada = capitais.get(i - 1);
            InfoCapital cap = selecionada.info_cidade;
            valores[0].setText(cap.pais);
            valores[1].setText(cap.idioma);
            valores[2].setText(Roteiro.fuso(cap.fuso));
            valores[3].setText(Idioma.hora(horaLocal(Calendar.getInstance().getTime(), cap.fuso)));
            valores[4].setText(Roteiro.moeda(cap));
            valores[5].setText(Roteiro.tomada(cap));
            valores[6].setText(Idioma.dinheiro(selecionada.info_voo.preco_passagem, 2));
            valores[7].setText(selecionada.info_voo.aeroporto_chegada + "  (" + Roteiro.duracao(selecionada.info_voo.tempo_voo) + ")");
            // HTML com largura fixa: o texto quebra linha em vez de estourar a tela
            String atracoes = cap.atracoes.length == 0 ? "-" : String.join(", ", cap.atracoes);
            valores[8].setText("<html><div style='width:430px'>" + atracoes + "</div></html>");
        });

        // Chegada = partida (Brasilia) + duracao do voo, convertida para o fuso da capital.
        calcular.addActionListener(e -> {
            if (selecionada == null) {
                aviso(Idioma.texto("lista.selecione"));
                return;
            }
            formato.setLenient(false); // recusa datas como 31/02
            try {
                Date partida = formato.parse(campoPartida.getText().trim());
                Calendar cal = Calendar.getInstance();
                cal.setTime(partida);
                cal.add(Calendar.MINUTE, (int) Math.round(selecionada.info_voo.tempo_voo * 60));
                Date chegadaLocal = horaLocal(cal.getTime(), selecionada.info_cidade.fuso);
                chegada.setText(Idioma.texto("viagem.chegada") + " " + Idioma.dataHora(chegadaLocal)
                        + " (" + Roteiro.fuso(selecionada.info_cidade.fuso) + ")");
            } catch (ParseException ex) {
                erro(frame, "erro.data.invalida");
            }
        });
        campoPartida.addActionListener(e -> calcular.doClick());

        exportar.addActionListener(e -> {
            if (selecionada == null)
                aviso(Idioma.texto("lista.selecione"));
            else
                exportar(selecionada);
        });

        fundo.add(tela);
        return fundo;
    }

    // Converte um horario de Brasilia para o horario local de um fuso (UTC).
    private static Date horaLocal(Date horarioBrasilia, double fuso) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(horarioBrasilia);
        cal.add(Calendar.MINUTE, (int) Math.round((fuso - FUSO_BRASILIA) * 60)); // em minutos: aceita UTC+5:30
        return cal.getTime();
    }

    // ---------------------------------------------------------------- tela Todas (JTable)

    private static JPanel criarTelaTodas() {
        PainelComFundo fundo = new PainelComFundo("/resources/aviao.jpg");
        JPanel tela = new JPanel(new BorderLayout());
        tela.setOpaque(false);

        String[] colunas = { Idioma.texto("col.nome"), Idioma.texto("col.pais"), Idioma.texto("col.idioma"), Idioma.texto("col.fuso"),
                Idioma.texto("col.moeda"), Idioma.texto("col.conversao"), Idioma.texto("col.tomada"),
                Idioma.texto("col.tensao"), Idioma.texto("col.passagem"), Idioma.texto("col.voo"),
                Idioma.texto("col.chegada") };

        // tabela so de leitura; getColumnClass faz a ordenacao de numeros funcionar como numero
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int coluna) {
                return getRowCount() > 0 ? getValueAt(0, coluna).getClass() : Object.class;
            }
        };
        for (GuiaTuristico g : capitais) {
            InfoCapital cap = g.info_cidade;
            modelo.addRow(new Object[] { cap.nome, cap.pais, cap.idioma, cap.fuso, cap.moeda.nome, cap.moeda.conversao,
                    cap.tomada.tipo, cap.tomada.tensao, g.info_voo.preco_passagem, g.info_voo.tempo_voo,
                    g.info_voo.aeroporto_chegada });
        }

        JTable tabela = new JTable(modelo);
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabela.setRowSorter(new TableRowSorter<>(modelo)); // clicar no cabecalho ordena
        tabela.setRowHeight(22);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        ajustarColunas(tabela);

        JPanel topo = painelTransparente();
        topo.add(rotulo(Idioma.texto("todas.titulo"), 40), restricoes());
        tela.add(topo, BorderLayout.NORTH);
        tela.add(rolagem, BorderLayout.CENTER);
        fundo.add(tela);
        return fundo;
    }

    // Largura de cada coluna = maior conteudo (cabecalho ou celula).
    private static void ajustarColunas(JTable tabela) {
        JTableHeader cabecalho = tabela.getTableHeader();
        for (int col = 0; col < tabela.getColumnCount(); col++) {
            TableColumn coluna = tabela.getColumnModel().getColumn(col);
            Component comp = cabecalho.getDefaultRenderer()
                    .getTableCellRendererComponent(tabela, coluna.getHeaderValue(), false, false, -1, col);
            int largura = comp.getPreferredSize().width + 20;
            for (int linha = 0; linha < tabela.getRowCount(); linha++) {
                comp = tabela.prepareRenderer(tabela.getCellRenderer(linha, col), linha, col);
                largura = Math.max(largura, comp.getPreferredSize().width + 20);
            }
            coluna.setPreferredWidth(largura);
        }
    }

    // ---------------------------------------------------------------- tela Mapa

    // Cada capital vira um ponto no mapa a partir da sua latitude/longitude reais (ver PainelMapa).
    private static JPanel criarTelaMapa() {
        mapa = new PainelMapa("/resources/mapa.jpg", true);
        for (GuiaTuristico g : capitais)
            mapa.adicionarCidade(g.info_cidade.nome, g.info_cidade.lat, g.info_cidade.lon, e -> mostrarGuia(g));
        return mapa;
    }

    // ---------------------------------------------------------------- dialogos comuns

    // Clique numa cidade do mapa. [NOVO - ADMIN] o administrador ve tambem o botao Remover.
    private static void mostrarGuia(GuiaTuristico g) {
        Object[] opcoes = usuario.admin
                ? new Object[] { Idioma.texto("lista.exportar"), Idioma.texto("nav.remover"), Idioma.texto("botao.fechar") }
                : new Object[] { Idioma.texto("lista.exportar"), Idioma.texto("botao.fechar") };
        int escolha = JOptionPane.showOptionDialog(frame, Roteiro.texto(g), g.info_cidade.nome,
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[opcoes.length - 1]);
        if (escolha == 0)
            exportar(g);
        else if (usuario.admin && escolha == 1)
            remover(g.info_cidade.nome);
    }

    private static void exportarEscolhendo() {
        if (capitais.isEmpty()) // pode acontecer se o administrador remover todas
            return;
        String[] nomes = new String[capitais.size()];
        for (int i = 0; i < nomes.length; i++)
            nomes[i] = capitais.get(i).info_cidade.nome;
        String inicial = selecionada != null ? selecionada.info_cidade.nome : nomes[0];
        Object escolha = JOptionPane.showInputDialog(frame, Idioma.texto("roteiro.escolha"),
                Idioma.texto("menu.arquivo.exportar"), JOptionPane.QUESTION_MESSAGE, null, nomes, inicial);
        if (escolha == null)
            return;
        for (GuiaTuristico g : capitais)
            if (g.info_cidade.nome.equals(escolha))
                exportar(g);
    }

    private static void exportar(GuiaTuristico g) {
        try {
            String caminho = Roteiro.exportar(g);
            JOptionPane.showMessageDialog(frame, Idioma.texto("roteiro.salvo") + "\n" + caminho,
                    Idioma.texto("lista.exportar"), JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            erro(frame, "erro.arquivo");
        }
    }

    public static void erro(Component pai, String chave) {
        JOptionPane.showMessageDialog(pai, Idioma.texto(chave), Idioma.texto("erro.titulo"), JOptionPane.ERROR_MESSAGE);
    }

    private static void aviso(String texto) {
        JOptionPane.showMessageDialog(frame, texto, Idioma.texto("aviso.titulo"), JOptionPane.WARNING_MESSAGE);
    }

    // ---------------------------------------------------------------- ajudantes visuais

    static JPanel painelTransparente() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    static GridBagConstraints restricoes() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 15, 10, 15);
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.anchor = GridBagConstraints.NORTHWEST;
        return c;
    }

    static JLabel rotulo(String texto, int tamanho) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.white);
        l.setFont(new Font("Garamond", Font.PLAIN, tamanho));
        return l;
    }

    static JButton botaoClaro(String texto) {
        JButton b = new JButton(texto);
        estiloClaro(b, 4, 12);
        return b;
    }

    // Fundo azul-claro com texto preto. setOpaque + borda propria fazem o fundo aparecer
    // tambem no macOS, cujo visual padrao (Aqua) ignora setBackground em botoes.
    static void estiloClaro(JButton b, int vertical, int horizontal) {
        b.setBackground(AZUL_CLARO);
        b.setForeground(Color.black);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL, 1),
                BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal)));
    }
}
