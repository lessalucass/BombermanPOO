import java.awt.Color;
import java.awt.Graphics2D;

public class Item extends Entidade {
    public static final int RAIO = 1;
    public static final int BOMBA = 2;
    public static final int SAIDA = 3;

    private int tipo;

    public Item(int tipo, int linha, int coluna) {
        super(linha, coluna);
        this.tipo = tipo;
    }

    public int getTipo() {
        return tipo;
    }

    @Override
    public char simbolo() {
        if (tipo == RAIO) {
            return '*';
        }
        if (tipo == BOMBA) {
            return '&';
        }
        return 'E';
    }

    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        String texto;
        if (tipo == RAIO) {
            g.setColor(Color.RED);
            texto = "R+";
        } else if (tipo == BOMBA) {
            g.setColor(Color.BLUE);
            texto = "B+";
        } else {
            g.setColor(Color.BLACK);
            texto = "SAIDA";
        }
        g.fillRect(x + 3, y + 3, tam - 6, tam - 6);
        g.setColor(Color.WHITE);
        g.drawString(texto, x + 5, y + tam / 2 + 5);
    }
}
