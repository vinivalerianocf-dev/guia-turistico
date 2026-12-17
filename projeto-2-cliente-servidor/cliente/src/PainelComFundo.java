

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;

// Painel que desenha uma imagem de fundo esticada (mesmo do Projeto I).
public class PainelComFundo extends JPanel {
    private Image imagem;

    public PainelComFundo(String caminhoImagem) {
        URL url = getClass().getResource(caminhoImagem);
        if (url != null)
            imagem = new ImageIcon(url).getImage();
        else
            System.err.println("Imagem nao encontrada: " + caminhoImagem);
        setLayout(new BorderLayout(10, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagem != null)
            g.drawImage(imagem, 0, 0, getWidth(), getHeight(), this);
    }
}
