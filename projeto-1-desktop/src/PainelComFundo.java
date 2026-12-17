import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class PainelComFundo extends JPanel {
    private Image imagem;

    public PainelComFundo(String caminhoImagem) {
        URL url = getClass().getResource(caminhoImagem);
        if (url != null) {
            imagem = new ImageIcon(url).getImage();
        } else {
            System.err.println("Imagem não encontrada: " + caminhoImagem);
        }
        setLayout(new BorderLayout(10, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagem != null) {
            g.drawImage(imagem, 0, 0, getWidth(), getHeight(), this);
        }
    }
}