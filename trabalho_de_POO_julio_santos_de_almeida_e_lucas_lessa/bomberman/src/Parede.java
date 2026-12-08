import java.awt.Color;
import java.awt.Graphics2D;

public class Parede extends Obstaculo {
    public Parede(int linha, int coluna) {
        super(linha, coluna);
    }

    @Override
    public boolean bloqueiaFogo() {
        return true;
    }

    @Override
    public void sofrerExplosao(Tabuleiro tabuleiro) {
    }

    @Override
    public char simbolo() {
        return 'X';
    }

    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        g.setColor(Color.GRAY);
        g.fillRect(x, y, tam, tam);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x, y, tam - 1, tam - 1);
    }
}
