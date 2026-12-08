import java.io.Serializable;
import java.util.ArrayList;

// ATENCAO: o Tabuleiro nao e sincronizado sozinho. Todas as threads acessam ele
// atraves dos metodos synchronized da classe Jogo (um unico "cadeado").
public class Tabuleiro implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int CIMA = 0;
    public static final int BAIXO = 1;
    public static final int ESQUERDA = 2;
    public static final int DIREITA = 3;
    public static final int[][] DIRECOES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    // quanto tempo (ms) o fogo da explosao fica na tela e continua mortal
    public static final int DURACAO_FOGO = 600;

    private int linhas;
    private int colunas;
    private Obstaculo[][] obstaculos;
    private int[][] fogo;
    private Jogador jogador;
    private ArrayList<Inimigo> inimigos = new ArrayList<Inimigo>();
    private ArrayList<Bomba> bombas = new ArrayList<Bomba>();
    private ArrayList<Item> itens = new ArrayList<Item>();
    private ArrayList<String> eventos = new ArrayList<String>();
    private boolean jogadorAtingido;

    public Tabuleiro(char[][] grade) {
        linhas = grade.length;
        colunas = grade[0].length;
        obstaculos = new Obstaculo[linhas][colunas];
        fogo = new int[linhas][colunas];
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                char ch = grade[l][c];
                if (ch == 'X') {
                    obstaculos[l][c] = new Parede(l, c);
                } else if (ch == '#') {
                    obstaculos[l][c] = new Caixote(l, c);
                } else if (ch == 'P') {
                    jogador = new Jogador(l, c);
                } else if (ch == 'C') {
                    inimigos.add(new InimigoComum(l, c));
                } else if (ch == 'R') {
                    inimigos.add(new InimigoRastreador(l, c));
                } else if (ch == 'S') {
                    inimigos.add(new InimigoSabotador(l, c));
                }
            }
        }
    }

    public static int sinal(int x) {
        if (x > 0) {
            return 1;
        }
        if (x < 0) {
            return -1;
        }
        return 0;
    }

    public int getLinhas() {
        return linhas;
    }

    public int getColunas() {
        return colunas;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public ArrayList<Inimigo> getInimigos() {
        return inimigos;
    }

    public ArrayList<Bomba> getBombas() {
        return bombas;
    }

    public ArrayList<Item> getItens() {
        return itens;
    }

    public boolean dentro(int l, int c) {
        return l >= 0 && c >= 0 && l < linhas && c < colunas;
    }

    public Obstaculo obstaculoEm(int l, int c) {
        return obstaculos[l][c];
    }

    public Bomba bombaEm(int l, int c) {
        for (Bomba b : bombas) {
            if (b.estaEm(l, c)) {
                return b;
            }
        }
        return null;
    }

    public Inimigo inimigoEm(int l, int c) {
        for (Inimigo i : inimigos) {
            if (i.estaEm(l, c)) {
                return i;
            }
        }
        return null;
    }

    public Item itemEm(int l, int c) {
        for (Item it : itens) {
            if (it.estaEm(l, c)) {
                return it;
            }
        }
        return null;
    }

    public Item itemVisivelEm(int l, int c) {
        if (obstaculos[l][c] == null) {
            return itemEm(l, c);
        }
        return null;
    }

    public boolean livreParaInimigo(int l, int c) {
        return dentro(l, c) && obstaculos[l][c] == null && bombaEm(l, c) == null && inimigoEm(l, c) == null;
    }

    public boolean celulaVazia(int l, int c) {
        return livreParaInimigo(l, c) && itemEm(l, c) == null && !jogador.estaEm(l, c);
    }

    public boolean caminhoLivre(int l1, int c1, int l2, int c2) {
        if (l1 != l2 && c1 != c2) {
            return false;
        }
        int dl = sinal(l2 - l1);
        int dc = sinal(c2 - c1);
        int l = l1 + dl;
        int c = c1 + dc;
        while (l != l2 || c != c2) {
            if (obstaculos[l][c] != null) {
                return false;
            }
            l += dl;
            c += dc;
        }
        return true;
    }

    public Bomba bombaDesarmavelPerto(int l, int c) {
        Bomba melhor = null;
        int menor = 7;
        for (Bomba b : bombas) {
            int d = Math.abs(b.getLinha() - l) + Math.abs(b.getColuna() - c);
            if (b.desarmavel() && d < menor) {
                menor = d;
                melhor = b;
            }
        }
        return melhor;
    }

    public boolean temPowerUpEscondidoPerto(int l, int c) {
        for (Item it : itens) {
            boolean perto = Math.abs(it.getLinha() - l) <= 3 && Math.abs(it.getColuna() - c) <= 3;
            if (it.getTipo() != Item.SAIDA && obstaculos[it.getLinha()][it.getColuna()] != null && perto) {
                return true;
            }
        }
        return false;
    }

    public void setObstaculo(Obstaculo o) {
        obstaculos[o.getLinha()][o.getColuna()] = o;
    }

    public void removerObstaculo(int l, int c) {
        obstaculos[l][c] = null;
    }

    public void adicionarItem(Item item) {
        itens.add(item);
    }

    public void removerItem(Item item) {
        itens.remove(item);
    }

    public void adicionarBomba(Bomba bomba) {
        bombas.add(bomba);
    }

    public void removerBomba(Bomba bomba) {
        bombas.remove(bomba);
    }

    public void removerInimigo(Inimigo inimigo) {
        inimigos.remove(inimigo);
    }

    public void setJogadorAtingido(boolean atingido) {
        jogadorAtingido = atingido;
    }

    public boolean isJogadorAtingido() {
        return jogadorAtingido;
    }

    public void adicionarEvento(String texto) {
        eventos.add(texto);
    }

    public ArrayList<String> getEventos() {
        return eventos;
    }

    public boolean emFogo(int l, int c) {
        return fogo[l][c] > 0;
    }

    // o fogo vai apagando com o passar do tempo
    public void atualizarFogo(long ms) {
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                if (fogo[l][c] > 0) {
                    fogo[l][c] -= (int) ms;
                }
            }
        }
    }

    // explosao em cruz: Norte, Sul, Oeste e Leste a partir de (l, c)
    public void detonar(int l, int c, int raio) {
        atingir(l, c);
        for (int[] d : DIRECOES) {
            for (int i = 1; i <= raio; i++) {
                int nl = l + d[0] * i;
                int nc = c + d[1] * i;
                if (!dentro(nl, nc)) {
                    break;
                }
                Obstaculo o = obstaculos[nl][nc];
                if (o != null && o.bloqueiaFogo()) {
                    break;
                }
                atingir(nl, nc);
                if (o != null) {
                    break;
                }
            }
        }
    }

    private void atingir(int l, int c) {
        fogo[l][c] = DURACAO_FOGO;
        // reacao em cadeia: a outra bomba explode no proximo tique da thread dela
        for (Bomba b : bombas) {
            if (b.estaEm(l, c)) {
                b.detonarAgora();
            }
        }
        ArrayList<Destrutivel> alvos = new ArrayList<Destrutivel>();
        if (obstaculos[l][c] != null) {
            alvos.add(obstaculos[l][c]);
        }
        for (Inimigo i : inimigos) {
            if (i.estaEm(l, c)) {
                alvos.add(i);
            }
        }
        if (jogador.estaEm(l, c)) {
            alvos.add(jogador);
        }
        for (Destrutivel d : alvos) {
            d.sofrerExplosao(this);
        }
    }
}
