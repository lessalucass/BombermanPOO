import java.awt.Color;

public class InimigoComum extends Inimigo {
    public InimigoComum(int linha, int coluna) {
        super(linha, coluna);
    }

    // anda devagar e sem rumo
    @Override
    public void mover(Tabuleiro tabuleiro) {
        andarAleatorio(tabuleiro);
    }

    @Override
    public int getIntervalo() {
        return 700;
    }

    @Override
    protected Color getCor() {
        return Color.RED;
    }

    @Override
    public char simbolo() {
        return 'C';
    }
}
