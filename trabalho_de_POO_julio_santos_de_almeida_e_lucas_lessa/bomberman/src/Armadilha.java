import java.awt.Graphics2D;

public class Armadilha extends Obstaculo {
    private boolean pareceParede;

    public Armadilha(int linha, int coluna, boolean pareceParede) {
        super(linha, coluna);
        this.pareceParede = pareceParede;
    }

    @Override
    public boolean explodeAoToque() {
        return true;
    }

    @Override
    public void sofrerExplosao(Tabuleiro tabuleiro) {
        tabuleiro.removerObstaculo(linha, coluna);
        tabuleiro.adicionarEvento("Uma armadilha explodiu!");
        tabuleiro.detonar(linha, coluna, 2);
    }

    @Override
    public char simbolo() {
        return 'T';
    }

    // a armadilha e camuflada: aparece igual a uma parede ou a um caixote
    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        if (pareceParede) {
            new Parede(linha, coluna).desenhar(g, x, y, tam);
        } else {
            new Caixote(linha, coluna).desenhar(g, x, y, tam);
        }
    }
}
