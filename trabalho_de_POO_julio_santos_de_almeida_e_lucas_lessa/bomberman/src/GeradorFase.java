import java.util.ArrayList;

public class GeradorFase {
    public static final int LINHAS = 15;
    public static final int COLUNAS = 21;

    // Espalha a saida e os power-ups escondidos dentro dos caixotes do mapa.
    // Se o mapa tiver um 'E', a saida fica nesse lugar (embaixo de um caixote).
    public static ArrayList<Item> sortearItens(char[][] g) {
        ArrayList<Item> itens = new ArrayList<Item>();
        ArrayList<int[]> caixotes = new ArrayList<int[]>();
        int[] saidaFixa = null;
        for (int l = 0; l < g.length; l++) {
            for (int c = 0; c < g[l].length; c++) {
                if (g[l][c] == 'E') {
                    g[l][c] = '#';
                    saidaFixa = new int[] {l, c};
                } else if (g[l][c] == '#') {
                    caixotes.add(new int[] {l, c});
                }
            }
        }
        if (saidaFixa == null && caixotes.size() > 0) {
            saidaFixa = caixotes.remove(Sorteio.entre(caixotes.size()));
        }
        if (saidaFixa != null) {
            itens.add(new Item(Item.SAIDA, saidaFixa[0], saidaFixa[1]));
        }
        for (int[] p : caixotes) {
            if (Sorteio.chance(25)) {
                if (Sorteio.chance(50)) {
                    itens.add(new Item(Item.RAIO, p[0], p[1]));
                } else {
                    itens.add(new Item(Item.BOMBA, p[0], p[1]));
                }
            }
        }
        return itens;
    }

    // Mapa aleatorio: usado so se a pasta "mapas" nao for encontrada.
    public static char[][] gerarAleatorio(int dificuldade) {
        char[][] g = new char[LINHAS][COLUNAS];
        for (int l = 0; l < LINHAS; l++) {
            for (int c = 0; c < COLUNAS; c++) {
                boolean borda = l == 0 || c == 0 || l == LINHAS - 1 || c == COLUNAS - 1;
                boolean pilar = l % 2 == 0 && c % 2 == 0;
                g[l][c] = (borda || pilar) ? 'X' : '.';
            }
        }
        g[1][1] = 'P';
        colocar(g, 'C', 3);
        colocar(g, 'R', 2);
        if (dificuldade == Jogo.DIFICIL) {
            colocar(g, 'S', 2);
        }
        for (int l = 1; l < LINHAS - 1; l++) {
            for (int c = 1; c < COLUNAS - 1; c++) {
                boolean longe = l + c > 3;
                if (g[l][c] == '.' && longe && Sorteio.chance(45)) {
                    g[l][c] = '#';
                }
            }
        }
        return g;
    }

    private static void colocar(char[][] g, char tipo, int quantidade) {
        int colocados = 0;
        while (colocados < quantidade) {
            int l = Sorteio.entre(LINHAS);
            int c = Sorteio.entre(COLUNAS);
            if (g[l][c] == '.' && l + c >= 8) {
                g[l][c] = tipo;
                colocados++;
            }
        }
    }
}
