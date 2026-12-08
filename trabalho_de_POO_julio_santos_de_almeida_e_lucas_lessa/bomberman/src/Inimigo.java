import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Inimigo extends Entidade implements Destrutivel {
    public Inimigo(int linha, int coluna) {
        super(linha, coluna);
    }

    // Um passo da patrulha. Chamado pela thread PatrulhaInimigo de cada inimigo.
    public abstract void mover(Tabuleiro tabuleiro);

    // Tempo (ms) que a thread do inimigo dorme entre um passo e outro: define a velocidade.
    public abstract int getIntervalo();

    // cada tipo de inimigo tem uma cor
    protected abstract Color getCor();

    protected boolean podeEntrar(Tabuleiro tabuleiro, int l, int c) {
        return tabuleiro.livreParaInimigo(l, c);
    }

    protected boolean andar(Tabuleiro tabuleiro, int dl, int dc) {
        if (podeEntrar(tabuleiro, linha + dl, coluna + dc)) {
            setPosicao(linha + dl, coluna + dc);
            return true;
        }
        return false;
    }

    protected void andarAleatorio(Tabuleiro tabuleiro) {
        int inicio = Sorteio.entre(4);
        for (int i = 0; i < 4; i++) {
            int[] d = Tabuleiro.DIRECOES[(inicio + i) % 4];
            if (andar(tabuleiro, d[0], d[1])) {
                return;
            }
        }
    }

    @Override
    public void sofrerExplosao(Tabuleiro tabuleiro) {
        tabuleiro.removerInimigo(this);
    }

    // bola com a cor do tipo e a letra do inimigo (C, R ou S)
    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        g.setColor(getCor());
        g.fillOval(x + 4, y + 4, tam - 8, tam - 8);
        g.setColor(Color.WHITE);
        g.drawString("" + simbolo(), x + tam / 2 - 4, y + tam / 2 + 5);
    }
}
