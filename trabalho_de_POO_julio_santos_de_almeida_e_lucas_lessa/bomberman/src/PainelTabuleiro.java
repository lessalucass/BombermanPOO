import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

// Desenha o tabuleiro. O Swing chama o paintComponent toda vez que a tela precisa ser
// redesenhada; a thread RelogioJogo pede isso (repaint) cerca de 20 vezes por segundo.
public class PainelTabuleiro extends JPanel {
    public static final int TAM = 36; // tamanho de cada celula em pixels

    private Jogo jogo;
    private boolean debug;
    private String tituloFim = "";
    private String detalheFim = "";

    public PainelTabuleiro() {
        setBackground(new Color(60, 130, 60)); // chao verde
        setFocusable(true); // precisa do foco para receber as teclas
        setPreferredSize(new Dimension(GeradorFase.COLUNAS * TAM, GeradorFase.LINHAS * TAM));
    }

    public void setJogo(Jogo jogo) {
        this.jogo = jogo;
        Tabuleiro t = jogo.getTabuleiro();
        setPreferredSize(new Dimension(t.getColunas() * TAM, t.getLinhas() * TAM));
        tituloFim = "";
        detalheFim = "";
        revalidate();
        repaint();
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
        repaint();
    }

    public void setTextoFim(String titulo, String detalhe) {
        tituloFim = titulo;
        detalheFim = detalhe;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0); // pinta o fundo verde
        if (jogo == null) {
            return;
        }
        Graphics2D g = (Graphics2D) g0;

        // synchronized: enquanto desenha, nenhuma thread do jogo pode alterar o tabuleiro
        synchronized (jogo) {
            Tabuleiro t = jogo.getTabuleiro();

            // itens que ja foram revelados (sem caixote em cima)
            for (Item it : t.getItens()) {
                if (t.obstaculoEm(it.getLinha(), it.getColuna()) == null) {
                    it.desenhar(g, x(it), y(it), TAM);
                }
            }
            // paredes, caixotes e armadilhas
            for (int l = 0; l < t.getLinhas(); l++) {
                for (int c = 0; c < t.getColunas(); c++) {
                    Obstaculo o = t.obstaculoEm(l, c);
                    if (o != null) {
                        o.desenhar(g, x(o), y(o), TAM);
                        if (debug) {
                            desenharDebug(g, t, o);
                        }
                    }
                }
            }
            for (Bomba b : t.getBombas()) {
                b.desenhar(g, x(b), y(b), TAM);
            }
            // fogo das explosoes
            g.setColor(Color.ORANGE);
            for (int l = 0; l < t.getLinhas(); l++) {
                for (int c = 0; c < t.getColunas(); c++) {
                    if (t.emFogo(l, c)) {
                        g.fillRect(c * TAM, l * TAM, TAM, TAM);
                    }
                }
            }
            for (Inimigo i : t.getInimigos()) {
                i.desenhar(g, x(i), y(i), TAM);
            }
            // o jogador pisca enquanto esta invulneravel
            Jogador j = t.getJogador();
            boolean piscando = jogo.invulneravel() && (System.currentTimeMillis() / 150) % 2 == 0;
            if (!piscando) {
                j.desenhar(g, x(j), y(j), TAM);
            }
        }

        if (jogo.getEstado() != Jogo.EM_ANDAMENTO) {
            desenharAviso(g, tituloFim, detalheFim);
        } else if (jogo.isPausado()) {
            desenharAviso(g, "PAUSADO", "Pressione P ou clique em Continuar");
        }
    }

    private int x(Entidade e) {
        return e.getColuna() * TAM;
    }

    private int y(Entidade e) {
        return e.getLinha() * TAM;
    }

    // modo DEBUG: escreve o que esta escondido no caixote e marca as armadilhas com T
    private void desenharDebug(Graphics2D g, Tabuleiro t, Obstaculo o) {
        g.setColor(Color.YELLOW);
        Item escondido = t.itemEm(o.getLinha(), o.getColuna());
        if (escondido != null) {
            g.drawString("" + escondido.simbolo(), x(o) + 4, y(o) + 14);
        }
        if (o.explodeAoToque()) {
            g.setColor(Color.RED);
            g.drawString("T", x(o) + 4, y(o) + 14);
        }
    }

    // faixa preta no meio da tela com uma mensagem (pausa ou fim de jogo)
    private void desenharAviso(Graphics2D g, String titulo, String detalhe) {
        int meio = getHeight() / 2;
        g.setColor(Color.BLACK);
        g.fillRect(0, meio - 50, getWidth(), 90);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString(titulo, 30, meio - 10);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString(detalhe, 30, meio + 20);
    }
}
