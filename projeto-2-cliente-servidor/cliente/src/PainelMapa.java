

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.ArrayList;

// Mapa-mundi que posiciona cidades a partir da latitude e longitude reais.
//
// Duas etapas, refeitas sempre que o painel muda de tamanho:
//  1) Area do mapa: a imagem e desenhada sem distorcer, no maior retangulo com a proporcao
//     dela que cabe no painel, centralizado (o que sobra fica em branco, igual ao fundo do mapa).
//  2) Projecao: latitude/longitude -> fracao da largura/altura da IMAGEM -> pixel na tela,
//     somando a posicao e o tamanho atuais dessa area.
public class PainelMapa extends JPanel {

    // Calibracao da imagem resources/mapa.jpg, que usa a projecao de Miller (sem a Antartida).
    // Medida em 11 pontos geograficos conhecidos (Cabo da Boa Esperanca, Cabo Horn, Tasmania,
    // Noruega, Alasca...): erro medio de ~4 px numa imagem de 1600 px de largura.
    //   x = U0 + DU * longitude            (fracao da largura da imagem)
    //   y = V0 - DV * miller(latitude)     (fracao da altura da imagem)
    private static final double U0 = 0.47305;   // onde fica a longitude 0 (Greenwich)
    private static final double DU = 0.0026097; // largura de 1 grau de longitude
    private static final double V0 = 0.61865;   // onde fica a linha do Equador
    private static final double DV = 0.29187;   // escala vertical da projecao de Miller

    private static final int RAIO = 4;

    private Image imagem;
    private int larguraImagem = 1, alturaImagem = 1;
    private final boolean mostrarNomes;
    private final ArrayList<Cidade> cidades = new ArrayList<>();
    private double destaqueLat = Double.NaN, destaqueLon = Double.NaN;

    private static class Cidade {
        String nome;
        double lat, lon;
        JButton botao; // null no mapa de previa (so o ponto)
    }

    public PainelMapa(String caminhoImagem, boolean mostrarNomes) {
        this.mostrarNomes = mostrarNomes;
        URL url = getClass().getResource(caminhoImagem);
        if (url != null) {
            imagem = new ImageIcon(url).getImage();
            larguraImagem = imagem.getWidth(null);
            alturaImagem = imagem.getHeight(null);
        } else {
            System.err.println("Imagem nao encontrada: " + caminhoImagem);
        }
        setLayout(null);
        setBackground(Color.white);
        // janela redimensionada -> recalcula a posicao de todos os nomes
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidate();
                repaint();
            }
        });
    }

    // ------------------------------------------------------------------ calculo da posicao

    // Retangulo (em pixels do painel) que a imagem do mapa ocupa de fato agora.
    public Rectangle areaDoMapa() {
        double escala = Math.min(getWidth() / (double) larguraImagem, getHeight() / (double) alturaImagem);
        int w = (int) Math.round(larguraImagem * escala);
        int h = (int) Math.round(alturaImagem * escala);
        return new Rectangle((getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
    }

    // Coordenada vertical da projecao de Miller (latitude em graus).
    public static double miller(double latitude) {
        double rad = Math.toRadians(latitude);
        return 1.25 * Math.log(Math.tan(Math.PI / 4 + 0.4 * rad));
    }

    // Latitude/longitude reais -> pixel dentro deste painel, no tamanho atual.
    public Point paraPixel(double lat, double lon) {
        Rectangle area = areaDoMapa();
        double u = U0 + DU * lon;           // 0 = borda esquerda da imagem, 1 = borda direita
        double v = V0 - DV * miller(lat);   // 0 = topo da imagem, 1 = base
        int x = area.x + (int) Math.round(u * area.width);
        int y = area.y + (int) Math.round(v * area.height);
        // a imagem nao mostra a Antartida nem o extremo do Pacifico: prende na borda do mapa
        x = Math.max(area.x, Math.min(area.x + area.width - 1, x));
        y = Math.max(area.y, Math.min(area.y + area.height - 1, y));
        return new Point(x, y);
    }

    // ------------------------------------------------------------------ cidades e destaque

    public void adicionarCidade(String nome, double lat, double lon, ActionListener aoClicar) {
        Cidade c = new Cidade();
        c.nome = nome;
        c.lat = lat;
        c.lon = lon;
        if (mostrarNomes) {
            c.botao = new JButton(nome);
            c.botao.setFont(new Font("SansSerif", Font.BOLD, 11));
            JanelaPrincipal.estiloClaro(c.botao, 1, 4); // azul-claro com texto preto
            c.botao.addActionListener(aoClicar);
            add(c.botao);
        }
        cidades.add(c);
        revalidate();
        repaint();
    }

    // Capital recem-cadastrada: o botao dela ganha borda laranja grossa (continua clicavel como os outros).
    public void destacarCidade(String nome) {
        for (Cidade c : cidades)
            if (c.botao != null && c.nome.equalsIgnoreCase(nome))
                c.botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(JanelaPrincipal.LARANJA, 3),
                        BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        revalidate();
        repaint();
    }

    // Anel laranja sobre um ponto (usado na previa do formulario de nova capital).
    public void destacar(double lat, double lon) {
        destaqueLat = lat;
        destaqueLon = lon;
        repaint();
    }

    public void limparDestaque() {
        destaqueLat = Double.NaN;
        repaint();
    }

    // ------------------------------------------------------------------ desenho

    // Chamado pelo Swing sempre que o painel e validado (inclusive apos redimensionar):
    // coloca o nome de cada cidade logo abaixo do seu ponto, sem sobrepor nomes vizinhos.
    @Override
    public void doLayout() {
        ArrayList<Rectangle> ocupados = new ArrayList<>();
        for (Cidade c : cidades) {
            if (c.botao == null)
                continue;
            Point p = paraPixel(c.lat, c.lon);
            Dimension d = c.botao.getPreferredSize();
            Rectangle r = new Rectangle(p.x - d.width / 2, p.y + RAIO + 3, d.width, d.height);
            boolean colidiu = true;
            while (colidiu) { // cidades proximas (Europa): empurra o nome para baixo
                colidiu = false;
                for (Rectangle o : ocupados)
                    if (o.intersects(r)) {
                        r.y = o.y + o.height + 1;
                        colidiu = true;
                    }
            }
            r.x = Math.max(0, Math.min(getWidth() - r.width, r.x));   // nao sai pelas laterais
            r.y = Math.max(0, Math.min(getHeight() - r.height, r.y)); // nem por cima/baixo
            ocupados.add(r);
            c.botao.setBounds(r);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Rectangle area = areaDoMapa();
        if (imagem != null)
            g2.drawImage(imagem, area.x, area.y, area.width, area.height, this);

        for (Cidade c : cidades) { // ponto exato de cada cidade
            Point p = paraPixel(c.lat, c.lon);
            g2.setColor(Color.white);
            g2.fillOval(p.x - RAIO - 1, p.y - RAIO - 1, 2 * RAIO + 2, 2 * RAIO + 2);
            g2.setColor(JanelaPrincipal.AZUL);
            g2.fillOval(p.x - RAIO, p.y - RAIO, 2 * RAIO, 2 * RAIO);
        }

        if (!Double.isNaN(destaqueLat)) {
            Point p = paraPixel(destaqueLat, destaqueLon);
            g2.setColor(JanelaPrincipal.LARANJA);
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(p.x - 10, p.y - 10, 20, 20);
            g2.fillOval(p.x - RAIO, p.y - RAIO, 2 * RAIO, 2 * RAIO);
        }
    }
}
