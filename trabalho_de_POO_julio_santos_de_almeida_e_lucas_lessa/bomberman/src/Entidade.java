import java.awt.Graphics2D;
import java.io.Serializable;

public abstract class Entidade implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int linha;
    protected int coluna;

    public Entidade(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setPosicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public boolean estaEm(int l, int c) {
        return linha == l && coluna == c;
    }

    public abstract char simbolo();

    // Cada entidade sabe se desenhar na celula (x, y) de lado "tam" pixels.
    // O PainelTabuleiro chama este metodo sem saber qual e a classe do objeto (polimorfismo).
    public abstract void desenhar(Graphics2D g, int x, int y, int tam);
}
