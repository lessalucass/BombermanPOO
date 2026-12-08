import java.awt.Color;
import java.awt.Graphics2D;

public class Caixote extends Obstaculo {
    public Caixote(int linha, int coluna) {
        super(linha, coluna);
    }

    @Override
    public void sofrerExplosao(Tabuleiro tabuleiro) {
        tabuleiro.removerObstaculo(linha, coluna);
    }

    @Override
    public char simbolo() {
        return '#';
    }

    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        g.setColor(new Color(160, 110, 60)); // marrom
        g.fillRect(x + 2, y + 2, tam - 4, tam - 4);
        g.setColor(Color.BLACK);
        g.drawRect(x + 2, y + 2, tam - 4, tam - 4);
    }
}
