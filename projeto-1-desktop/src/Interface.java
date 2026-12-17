import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Properties;

public class Interface {
    public static void main(String[] args) throws Exception {

        RepositorioCapitaisMySQL repo = new RepositorioCapitaisMySQL();
        // repo.carregar(conn);

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JPanel layout = new JPanel(new BorderLayout());

        // janelas
        CardLayout cards = new CardLayout();
        JPanel painelprincipal = new JPanel(cards);

        // painel lateral + botoes
        GridBagLayout painelLateral = new GridBagLayout();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        JPanel lateral = new JPanel(painelLateral);
        lateral.setBackground(Color.decode("#01044A"));

        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.PAGE_START;
        JButton inicio = new JButton("Inicio");
        inicio.setForeground(Color.white);
        inicio.setContentAreaFilled(false);
        inicio.setBorderPainted(false);
        inicio.setFocusPainted(false);
        inicio.setOpaque(false);
        lateral.add(inicio, c);
        inicio.addActionListener(e -> {
            cards.show(painelprincipal, "paginainicial");
        });

        c.gridx = 0;
        c.gridy = 1;
        c.anchor = GridBagConstraints.PAGE_START;
        JButton busca = new JButton("Busca por nome");
        busca.setForeground(Color.white);
        busca.setContentAreaFilled(false);
        busca.setBorderPainted(false);
        busca.setFocusPainted(false);
        busca.setOpaque(false);
        lateral.add(busca, c);
        busca.addActionListener(e -> {
            cards.show(painelprincipal, "paginabusca");
        });

        c.gridx = 0;
        c.gridy = 2;
        c.anchor = GridBagConstraints.PAGE_START;
        JButton lista = new JButton("Escolher da lista");
        lista.setForeground(Color.white);
        lista.setContentAreaFilled(false);
        lista.setBorderPainted(false);
        lista.setFocusPainted(false);
        lista.setOpaque(false);
        lateral.add(lista, c);
        lista.addActionListener(e -> {
            cards.show(painelprincipal, "paginalista");
        });

        c.gridx = 0;
        c.gridy = 3;
        c.anchor = GridBagConstraints.PAGE_START;
        JButton todas = new JButton("Ver todas");
        todas.setForeground(Color.white);
        todas.setContentAreaFilled(false);
        todas.setBorderPainted(false);
        todas.setFocusPainted(false);
        todas.setOpaque(false);
        lateral.add(todas, c);
        todas.addActionListener(e -> {
            cards.show(painelprincipal, "paginatodas");
        });

        c.gridx = 0;
        c.gridy = 4;
        c.weighty = 1;
        c.anchor = GridBagConstraints.PAGE_START;
        JButton mapa = new JButton("Mapa");
        mapa.setForeground(Color.white);
        mapa.setContentAreaFilled(false);
        mapa.setBorderPainted(false);
        mapa.setFocusPainted(false);
        mapa.setOpaque(false);
        lateral.add(mapa, c);
        mapa.addActionListener(e -> {
            cards.show(painelprincipal, "paginamapa");
        });

        c.gridx = 0;
        c.gridy = 5;
        c.anchor = GridBagConstraints.PAGE_END;
        JButton sair = new JButton("Sair");
        sair.setForeground(Color.white);
        sair.setContentAreaFilled(false);
        sair.setBorderPainted(false);
        sair.setFocusPainted(false);
        sair.setOpaque(false);
        lateral.add(sair, c);
        sair.addActionListener(e -> {
            System.exit(0);
        });

        // painel titulo
        JPanel titulo = new JPanel();
        JLabel textotitulo = new JLabel("Guia Turístico");
        textotitulo.setFont(new Font("Garamond", Font.PLAIN, 60));
        textotitulo.setForeground(Color.white);
        titulo.setBackground(Color.decode("#01044A"));
        titulo.setBorder(BorderFactory.createMatteBorder(0, 0, 5, 0, Color.decode("#B55100")));
        titulo.add(textotitulo);

        // tela inicial
        GridBagLayout painelinicial = new GridBagLayout();
        GridBagConstraints ci = new GridBagConstraints();
        ci.insets = new Insets(15, 15, 15, 15);

        PainelComFundo fundoinicio = new PainelComFundo("/resources/aviao2.jpg");
        JPanel telainicial = new JPanel(painelinicial);

        ci.gridx = 0;
        ci.gridy = 0;
        ci.anchor = GridBagConstraints.NORTHWEST;
        ci.weightx = 1;
        JLabel recepcao = new JLabel("Bem vindo ao guia turístico!");
        recepcao.setForeground(Color.white);
        recepcao.setFont(new Font("Garamond", Font.PLAIN, 40));
        telainicial.add(recepcao, ci);
        ci.gridx = 0;
        ci.gridy = 1;
        ci.anchor = GridBagConstraints.NORTHWEST;
        ci.weightx = 1;
        JLabel infosinicio1 = new JLabel("Estão cadastradas 10 capitais turísticas globais.");
        infosinicio1.setForeground(Color.white);
        infosinicio1.setFont(new Font("Garamond", Font.PLAIN, 20));
        telainicial.add(infosinicio1, ci);
        ci.gridx = 0;
        ci.gridy = 2;
        ci.anchor = GridBagConstraints.NORTHWEST;
        ci.weighty = 1;
        ci.weightx = 1;
        JLabel infosinicio2 = new JLabel("Selecione ao lado o menu desejado.");
        infosinicio2.setForeground(Color.white);
        infosinicio2.setFont(new Font("Garamond", Font.PLAIN, 20));
        telainicial.add(infosinicio2, ci);

        telainicial.setOpaque(false);
        fundoinicio.add(telainicial);
        painelprincipal.add(fundoinicio, "paginainicial");

        // tela busca
        PainelComFundo fundobusca = new PainelComFundo("/resources/aviao2.jpg");
        JPanel telabusca = new JPanel(new BorderLayout());
        telabusca.setOpaque(false);

        GridBagLayout layouttitulobusca = new GridBagLayout();
        GridBagConstraints lt = new GridBagConstraints();
        lt.insets = new Insets(15, 15, 15, 15);
        JPanel titulobusca = new JPanel(layouttitulobusca);
        JLabel infobusca = new JLabel("Buscar por nome");
        infobusca.setForeground(Color.white);
        infobusca.setFont(new Font("Garamond", Font.PLAIN, 40));
        lt.anchor = GridBagConstraints.NORTHWEST;
        lt.weightx = 1;
        titulobusca.add(infobusca, lt);
        titulobusca.setOpaque(false);
        telabusca.add(titulobusca, BorderLayout.NORTH);

        JPanel painelbusca = new JPanel(new BorderLayout());
        painelbusca.setOpaque(false);
        telabusca.add(painelbusca, BorderLayout.CENTER);

        JPanel pesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pesquisa.setOpaque(false);
        JLabel labelpesquisa = new JLabel("  Digite o nome da capital:");
        labelpesquisa.setForeground(Color.white);
        labelpesquisa.setFont(new Font("Garamond", Font.PLAIN, 20));
        pesquisa.add(labelpesquisa);
        painelbusca.add(pesquisa, BorderLayout.NORTH);

        JTextField texto = new JTextField(20);
        pesquisa.add(texto);

        JButton buscar = new JButton("Buscar");
        buscar.setForeground(Color.white);
        buscar.setBackground(Color.decode("#01044A"));
        pesquisa.add(buscar);
        buscar.addActionListener(action -> {
            Connection conn = null;
            try {
                ConexaoBD bd = new ConexaoBD();
                conn = bd.conectar();
                conn.setAutoCommit(false);
                GuiaTuristico buscado = repo.pesquisar(conn, texto.getText());
                JOptionPane.showMessageDialog(frame, buscado.getResumoCompleto());

            } catch (Exception e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            }
        });

        fundobusca.add(telabusca);
        painelprincipal.add(fundobusca, "paginabusca");

        // tela lista
        PainelComFundo fundolista = new PainelComFundo("/resources/aviao2.jpg");
        JPanel telalista = new JPanel(new BorderLayout());
        telalista.setOpaque(false);

        GridBagLayout layouttitulolista = new GridBagLayout();
        GridBagConstraints tl = new GridBagConstraints();
        tl.insets = new Insets(15, 15, 15, 15);

        JPanel titulolista = new JPanel(layouttitulolista);
        JLabel infolista = new JLabel("Escolher da lista");
        infolista.setForeground(Color.white);
        infolista.setFont(new Font("Garamond", Font.PLAIN, 40));
        tl.anchor = GridBagConstraints.NORTHWEST;
        tl.weightx = 1;
        titulolista.add(infolista, tl);
        titulolista.setOpaque(false);
        telalista.add(titulolista, BorderLayout.NORTH);

        JPanel paineldrop = new JPanel(new BorderLayout());
        paineldrop.setOpaque(false);
        telalista.add(paineldrop, BorderLayout.CENTER);

        JPanel drop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        drop.setOpaque(false);
        JLabel droplabel = new JLabel("  Capitais:");
        droplabel.setForeground(Color.white);
        droplabel.setFont(new Font("Garamond", Font.PLAIN, 20));
        drop.add(droplabel);
        paineldrop.add(drop);

        GridBagLayout layoutpainelcapital = new GridBagLayout();
        GridBagConstraints pc = new GridBagConstraints();
        pc.insets = new Insets(5, 5, 5, 5);

        JPanel painelcapital = new JPanel(layoutpainelcapital);
        painelcapital.setOpaque(false);
        telalista.add(painelcapital, BorderLayout.SOUTH);

        JPanel subpainelnome = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpainelnome.setOpaque(false);
        JLabel infosubnome = new JLabel("Nome:");
        JLabel respostanome = new JLabel();
        infosubnome.setForeground(Color.white);
        infosubnome.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubnome.setOpaque(false);
        respostanome.setForeground(Color.white);
        respostanome.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostanome.setOpaque(false);
        subpainelnome.add(infosubnome);
        subpainelnome.add(respostanome);
        pc.gridx = 0;
        pc.gridy = 0;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpainelnome, pc);

        JPanel subpainelidioma = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpainelidioma.setOpaque(false);
        JLabel infosubidioma = new JLabel("Idioma:");
        JLabel respostaidioma = new JLabel();
        infosubidioma.setForeground(Color.white);
        infosubidioma.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubidioma.setOpaque(false);
        respostaidioma.setForeground(Color.white);
        respostaidioma.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostaidioma.setOpaque(false);
        subpainelidioma.add(infosubidioma);
        subpainelidioma.add(respostaidioma);
        pc.gridx = 0;
        pc.gridy = 1;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpainelidioma, pc);

        JPanel subpainelfuso = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpainelfuso.setOpaque(false);
        JLabel infosubfuso = new JLabel("Fuso horário:");
        JLabel respostafuso = new JLabel();
        infosubfuso.setForeground(Color.white);
        infosubfuso.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubfuso.setOpaque(false);
        respostafuso.setForeground(Color.white);
        respostafuso.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostafuso.setOpaque(false);
        subpainelfuso.add(infosubfuso);
        subpainelfuso.add(respostafuso);
        pc.gridx = 0;
        pc.gridy = 2;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpainelfuso, pc);

        JPanel subpainelmoeda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpainelmoeda.setOpaque(false);
        JLabel infosubmoeda = new JLabel("Moeda:");
        JLabel respostamoeda = new JLabel();
        infosubmoeda.setForeground(Color.white);
        infosubmoeda.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubmoeda.setOpaque(false);
        respostamoeda.setForeground(Color.white);
        respostamoeda.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostamoeda.setOpaque(false);
        subpainelmoeda.add(infosubmoeda);
        subpainelmoeda.add(respostamoeda);
        pc.gridx = 0;
        pc.gridy = 3;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpainelmoeda, pc);

        JPanel subpaineltomada = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpaineltomada.setOpaque(false);
        JLabel infosubtomada = new JLabel("Tomada:");
        JLabel respostatomada = new JLabel();
        infosubtomada.setForeground(Color.white);
        infosubtomada.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubtomada.setOpaque(false);
        respostatomada.setForeground(Color.white);
        respostatomada.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostatomada.setOpaque(false);
        subpaineltomada.add(infosubtomada);
        subpaineltomada.add(respostatomada);
        pc.gridx = 0;
        pc.gridy = 4;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpaineltomada, pc);

        JPanel subpainelpassagem = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subpainelpassagem.setOpaque(false);
        JLabel infosubpassagem = new JLabel("Passagem:");
        JLabel respostapassagem = new JLabel();
        infosubpassagem.setForeground(Color.white);
        infosubpassagem.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubpassagem.setOpaque(false);
        respostapassagem.setForeground(Color.white);
        respostapassagem.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostapassagem.setOpaque(false);
        subpainelpassagem.add(infosubpassagem);
        subpainelpassagem.add(respostapassagem);
        pc.gridx = 0;
        pc.gridy = 5;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        painelcapital.add(subpainelpassagem, pc);

        JPanel subpainelvoo = new JPanel();
        subpainelvoo.setOpaque(false);
        JLabel infosubvoo = new JLabel("Voo:");
        JLabel respostavoo = new JLabel();
        infosubvoo.setForeground(Color.white);
        infosubvoo.setFont(new Font("Garamond", Font.PLAIN, 20));
        infosubvoo.setOpaque(false);
        respostavoo.setForeground(Color.white);
        respostavoo.setFont(new Font("Garamond", Font.PLAIN, 20));
        respostavoo.setOpaque(false);
        subpainelvoo.add(infosubvoo);
        subpainelvoo.add(respostavoo);
        pc.gridx = 0;
        pc.gridy = 6;
        pc.anchor = GridBagConstraints.NORTHWEST;
        pc.weightx = 1;
        pc.weighty = 1;
        painelcapital.add(subpainelvoo, pc);

        JComboBox dropdown = new JComboBox();
        dropdown.addItem("Selecione uma capital");
        drop.add(dropdown);
        ArrayList<String> nomes = null;
        try {
            Connection conn = null;
            try {
                ConexaoBD bd = new ConexaoBD();
                conn = bd.conectar();
                conn.setAutoCommit(false);

                nomes = repo.getNomes(conn);

            } catch (Exception e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (String nome : nomes) {
            dropdown.addItem(nome);
        }
        dropdown.addActionListener(action -> {
            Object selecionado = dropdown.getSelectedItem();
            String capt = String.valueOf(selecionado);

            Connection conn = null;
            try {
                ConexaoBD bd = new ConexaoBD();
                conn = bd.conectar();
                conn.setAutoCommit(false);

                GuiaTuristico buscado = repo.pesquisar(conn, capt);
                // JOptionPane.showMessageDialog(frame, buscado.getResumoCompleto());

                respostanome.setText(buscado.info_cidade.nome);
                respostaidioma.setText(buscado.info_cidade.idioma);
                respostafuso.setText("UTC " + (buscado.info_cidade.fuso >= 0 ? "+" : "") + buscado.info_cidade.fuso);
                respostamoeda.setText(buscado.info_cidade.moeda.nome + " | R$ " + buscado.info_cidade.moeda.conversao);
                respostatomada.setText(
                        buscado.info_cidade.tomada.tipoTomada + " | " + buscado.info_cidade.tomada.tensao + " V");
                respostapassagem.setText("R$ " + buscado.info_voo.preco_passagem);
                respostavoo.setText(buscado.info_voo.aeroporto_partida + " | " + buscado.info_voo.aeroporto_chegada
                        + " | " + buscado.info_voo.tempo_voo + " h");

            } catch (Exception e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            }

        });

        fundolista.add(telalista);
        painelprincipal.add(fundolista, "paginalista");

        // tela todas
        PainelComFundo fundotodas = new PainelComFundo("/resources/aviao2.jpg");
        JPanel telatodas = new JPanel(new BorderLayout());

        GridBagLayout layouttitulotodas = new GridBagLayout();
        GridBagConstraints tt = new GridBagConstraints();
        tt.insets = new Insets(15, 15, 15, 15);
        JPanel titulotodas = new JPanel(layouttitulotodas);
        tt.anchor = GridBagConstraints.NORTHWEST;
        tt.weightx = 1;
        titulotodas.setOpaque(false);
        JLabel infotodas = new JLabel("Capitais Disponíveis");
        infotodas.setForeground(Color.white);
        infotodas.setFont(new Font("Garamond", Font.PLAIN, 40));

        titulotodas.add(infotodas, tt);
        telatodas.add(titulotodas, BorderLayout.NORTH);

        telatodas.setOpaque(false);
        fundotodas.add(telatodas);
        painelprincipal.add(fundotodas, "paginatodas");

        JPanel paineltabela = new JPanel(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane();
        try {
            Connection conn = null;
            try {
                ConexaoBD bd = new ConexaoBD();
                conn = bd.conectar();
                conn.setAutoCommit(false);

                scrollPane = repo.criarTabelaCapitais(conn, "%");

            } catch (Exception e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e1) {
                        System.out.print(e1.getStackTrace());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        paineltabela.setOpaque(false);

        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        paineltabela.add(scrollPane, BorderLayout.CENTER);
        telatodas.add(paineltabela, BorderLayout.CENTER);

        // tela mapa
        PainelComFundo fundomapa = new PainelComFundo("/resources/MAPA-DO-MUNDO-1 (1).jpg");
        fundomapa.setLayout(null);

        String[][] cidadesMapa = {
                { "Cidade do México", "110", "323" },
                { "Brasília", "250", "470" },
                { "Buenos Aires", "215", "550" },
                { "Lisboa", "317", "280" },
                { "Londres", "320", "210" },
                { "Paris", "350", "230" },
                { "Roma", "380", "250" },
                { "Cairo", "420", "300" },
                { "Tokyo", "630", "270" },
                { "Sydney", "650", "520" }
        };

        for (String[] cidade : cidadesMapa) {
            String nomeCidade = cidade[0];
            JButton botaoCidade = new JButton(nomeCidade);
            botaoCidade.setBounds(Integer.parseInt(cidade[1]), Integer.parseInt(cidade[2]), 120, 25);
            botaoCidade.setForeground(Color.white);
            botaoCidade.setBackground(Color.decode("#01044A"));
            botaoCidade.setFocusPainted(false);
            fundomapa.add(botaoCidade);
            botaoCidade.addActionListener(action -> {
                try {
                    Connection conn = null;
                    try {
                        ConexaoBD bd = new ConexaoBD();
                        conn = bd.conectar();
                        conn.setAutoCommit(false);

                        GuiaTuristico temp = repo.pesquisar(conn, nomeCidade);
                        JOptionPane.showMessageDialog(frame, temp.getResumoCompleto());

                    } catch (Exception e) {
                        e.printStackTrace();
                        if (conn != null) {
                            try {
                                conn.rollback();
                            } catch (SQLException e1) {
                                System.out.print(e1.getStackTrace());
                            }
                        }
                    } finally {
                        if (conn != null) {
                            try {
                                conn.close();
                            } catch (SQLException e1) {
                                System.out.print(e1.getStackTrace());
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            });
            painelprincipal.add(fundomapa, "paginamapa");
        }

        // adiciona tudo
        layout.add(titulo, BorderLayout.NORTH);
        layout.add(lateral, BorderLayout.WEST);
        layout.add(painelprincipal, BorderLayout.CENTER);
        frame.add(layout);

        frame.setVisible(true);
    }
}
