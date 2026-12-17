import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCapitaisMySQL {
    private List<GuiaTuristico> capitais;

    public RepositorioCapitaisMySQL() {
        this.capitais = new ArrayList<>();
    }

    public List<GuiaTuristico> getTodas() {
        return capitais;
    }

    public GuiaTuristico buscarPorNome(String nome) {
        if (nome == null) return null;
        String alvo = nome.trim().toLowerCase();
        for (GuiaTuristico g : capitais) {
            if (g.info_cidade.nome.toLowerCase().equals(alvo)) {
                return g;
            }
        }
        return null;
    }

    public ArrayList<String> getNomes(Connection conn) {
        ArrayList<String> nomes = new ArrayList<>();

        String sqlSelect = "SELECT nome FROM capitais ORDER BY id";
        PreparedStatement stm = null;
        ResultSet rs = null;
        try {
            stm = conn.prepareStatement(sqlSelect);
            rs = stm.executeQuery();
            while (rs.next()) {
                nomes.add(rs.getString(1));
            }
            return nomes;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException e1) {
                System.out.print(e1.getStackTrace());
            }
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
            if (stm != null) {
                try {
                    stm.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
        }
        return null;
    }

    public GuiaTuristico pesquisar(Connection conn, String target) {
        String sqlSelect = "SELECT id, nome, idioma, fuso, moeda_nome, moeda_conversao, "
                + "tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, "
                + "aeroporto_partida, aeroporto_chegada "
                + "FROM capitais WHERE nome LIKE ?";
        PreparedStatement stm = null;
        ResultSet rs = null;
        try {
            stm = conn.prepareStatement(sqlSelect);
            stm.setString(1, target);
            rs = stm.executeQuery();


            if (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String idioma = rs.getString("idioma");
                int fuso = rs.getInt("fuso");

                Moeda moeda = new Moeda(
                        rs.getString("moeda_nome"),
                        rs.getDouble("moeda_conversao"));

                Tomada tomada = new Tomada(
                        rs.getString("tomada_tipo"),
                        rs.getInt("tomada_tensao"));

                String[] atracoes = carregarAtracoes(conn, id);

                InfoCapital info = new InfoCapital(nome, idioma, moeda, atracoes, fuso, tomada);

                InfoVoo voo = new InfoVoo(
                        rs.getDouble("preco_passagem"),
                        rs.getDouble("tempo_voo"),
                        rs.getString("aeroporto_chegada"));
                voo.aeroporto_partida = rs.getString("aeroporto_partida");

                return new GuiaTuristico(info, voo);
            } else {
                JOptionPane.showMessageDialog(null, "Capital não encontrada.");
                return null;
            }


        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException e1) {
                System.out.print(e1.getStackTrace());
            }
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
            if (stm != null) {
                try {
                    stm.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
        }
        return null;
    }

    public void carregar(Connection conn) {
        String sqlSelect = "SELECT id, nome, idioma, fuso, moeda_nome, moeda_conversao, "
                + "tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, "
                + "aeroporto_partida, aeroporto_chegada "
                + "FROM capitais ORDER BY id";
        PreparedStatement stm = null;
        ResultSet rs = null;
        try {
            stm = conn.prepareStatement(sqlSelect);
            rs = stm.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String idioma = rs.getString("idioma");
                int fuso = rs.getInt("fuso");

                Moeda moeda = new Moeda(
                        rs.getString("moeda_nome"),
                        rs.getDouble("moeda_conversao"));

                Tomada tomada = new Tomada(
                        rs.getString("tomada_tipo"),
                        rs.getInt("tomada_tensao"));

                String[] atracoes = carregarAtracoes(conn, id);

                InfoCapital info = new InfoCapital(nome, idioma, moeda, atracoes, fuso, tomada);

                InfoVoo voo = new InfoVoo(
                        rs.getDouble("preco_passagem"),
                        rs.getDouble("tempo_voo"),
                        rs.getString("aeroporto_chegada"));
                voo.aeroporto_partida = rs.getString("aeroporto_partida");

                capitais.add(new GuiaTuristico(info, voo));
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException e1) {
                System.out.print(e1.getStackTrace());
            }
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
            if (stm != null) {
                try {
                    stm.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
        }
    }

    private String[] carregarAtracoes(Connection conn, int capitalId) {
        String sqlSelect = "SELECT nome FROM atracoes WHERE capital_id = ? ORDER BY ordem";
        PreparedStatement stm = null;
        ResultSet rs = null;
        ArrayList<String> lista = new ArrayList<>();
        try {
            stm = conn.prepareStatement(sqlSelect);
            stm.setInt(1, capitalId);
            rs = stm.executeQuery();
            while (rs.next()) {
                lista.add(rs.getString("nome"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException e1) {
                System.out.print(e1.getStackTrace());
            }
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
            if (stm != null) {
                try {
                    stm.close();
                } catch (SQLException e1) {
                    System.out.print(e1.getStackTrace());
                }
            }
        }
        return lista.toArray(new String[0]);
    }

    public JScrollPane criarTabelaCapitais(Connection conn, String target) {

        String[] colunas = {
                "ID", "Nome", "Idioma", "Fuso", "Moeda", "Conversão",
                "Tipo Tomada", "Tensão", "Preço Passagem", "Tempo Voo",
                "Aero Partida", "Aero Chegada"
        };

        DefaultTableModel modelo = new DefaultTableModel(colunas, 0);
        JTable tabela = new JTable(modelo);

        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabela.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(tabela);

        String sqlSelect = "SELECT id, nome, idioma, fuso, moeda_nome, moeda_conversao, "
                + "tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, "
                + "aeroporto_partida, aeroporto_chegada "
                + "FROM capitais WHERE nome LIKE ?";

        try (PreparedStatement stm = conn.prepareStatement(sqlSelect)) {
            stm.setString(1, target);

            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = {
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("idioma"),
                            rs.getInt("fuso"),
                            rs.getString("moeda_nome"),
                            rs.getDouble("moeda_conversao"),
                            rs.getString("tomada_tipo"),
                            rs.getInt("tomada_tensao"),
                            rs.getDouble("preco_passagem"),
                            rs.getDouble("tempo_voo"),
                            rs.getString("aeroporto_partida"),
                            rs.getString("aeroporto_chegada")
                    };
                    modelo.addRow(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }


        TableRowSorter<DefaultTableModel> ordenador = new TableRowSorter<>(modelo);
        tabela.setRowSorter(ordenador);

        ajustarColunas(tabela);

        return scrollPane;
    }

    public static void ajustarColunas(JTable tabela) {

        SwingUtilities.invokeLater(() -> {

            tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            JTableHeader header = tabela.getTableHeader();
            if (header == null) return;

            for (int col = 0; col < tabela.getColumnCount(); col++) {
                TableColumn tableColumn = tabela.getColumnModel().getColumn(col);

                TableCellRenderer headerRenderer = tableColumn.getHeaderRenderer();
                if (headerRenderer == null) {
                    headerRenderer = header.getDefaultRenderer();
                }
                Component headerComp = headerRenderer.getTableCellRendererComponent(
                        tabela, tableColumn.getHeaderValue(), false, false, -1, col
                );
                int larguraMaxima = headerComp.getPreferredSize().width;

                for (int row = 0; row < tabela.getRowCount(); row++) {
                    TableCellRenderer cellRenderer = tabela.getCellRenderer(row, col);
                    Component cellComp = tabela.prepareRenderer(cellRenderer, row, col);
                    larguraMaxima = Math.max(cellComp.getPreferredSize().width + 20, larguraMaxima);
                }

                tableColumn.setPreferredWidth(larguraMaxima);
                tableColumn.setMinWidth(larguraMaxima);
            }

            tabela.revalidate();
            tabela.repaint();
        });
    }
}
