import java.awt.Color;

public class InimigoRastreador extends Inimigo {
    public InimigoRastreador(int linha, int coluna) {
        super(linha, coluna);
    }

    // se enxerga o jogador em linha reta, vai atras dele; senao anda aleatoriamente
    @Override
    public void mover(Tabuleiro tabuleiro) {
        Jogador j = tabuleiro.getJogador();
        if (tabuleiro.caminhoLivre(linha, coluna, j.getLinha(), j.getColuna())) {
            andar(tabuleiro, Tabuleiro.sinal(j.getLinha() - linha), Tabuleiro.sinal(j.getColuna() - coluna));
        } else {
            andarAleatorio(tabuleiro);
        }
    }

    @Override
    public int getIntervalo() {
        return 450;
    }

    @Override
    protected Color getCor() {
        return Color.MAGENTA;
    }

    @Override
    public char simbolo() {
        return 'R';
    }
}
