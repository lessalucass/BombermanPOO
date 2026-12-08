import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

// Le os mapas da pasta "mapas". Arquivos "facil*.txt" sao do nivel facil
// e "dificil*.txt" do nivel dificil. Legenda dos caracteres:
//   X parede   # caixote   . vazio   P jogador   E saida (fica embaixo de um caixote)
//   C inimigo comum   R rastreador   S sabotador
public class CarregadorMapa {
    public static final String PASTA = "mapas";
    private static final String VALIDOS = "X#.PECRS";

    public static ArrayList<String> listar(int dificuldade) {
        String prefixo = dificuldade == Jogo.FACIL ? "facil" : "dificil";
        ArrayList<String> nomes = new ArrayList<String>();
        File[] arquivos = new File(PASTA).listFiles();
        if (arquivos == null) {
            return nomes;
        }
        for (File f : arquivos) {
            String nome = f.getName();
            if (nome.startsWith(prefixo) && nome.endsWith(".txt")) {
                nomes.add(nome);
            }
        }
        return nomes;
    }

    // sorteia um dos mapas da dificuldade; devolve null se nao houver nenhum
    public static String sortear(int dificuldade) {
        ArrayList<String> nomes = listar(dificuldade);
        if (nomes.size() == 0) {
            return null;
        }
        return nomes.get(Sorteio.entre(nomes.size()));
    }

    public static char[][] carregar(String nomeArquivo, int dificuldade) throws ArquivoJogoException {
        String texto;
        try {
            texto = Files.readString(Path.of(PASTA, nomeArquivo));
        } catch (IOException e) {
            throw new ArquivoJogoException("Não foi possível ler o mapa " + nomeArquivo);
        }

        ArrayList<String> linhas = new ArrayList<String>();
        for (String linha : texto.split("\n")) {
            linha = linha.strip();
            if (linha.isBlank() || linha.startsWith("//")) {
                continue;
            }
            linhas.add(linha);
        }
        if (linhas.size() == 0) {
            throw new ArquivoJogoException("O mapa " + nomeArquivo + " está vazio.");
        }

        int largura = linhas.get(0).length();
        char[][] grade = new char[linhas.size()][largura];
        int jogadores = 0;
        for (int l = 0; l < linhas.size(); l++) {
            String linha = linhas.get(l);
            if (linha.length() != largura) {
                throw new ArquivoJogoException("Mapa " + nomeArquivo + ": a linha " + (l + 1) + " tem tamanho diferente das outras.");
            }
            for (int c = 0; c < largura; c++) {
                char ch = linha.charAt(c);
                if (VALIDOS.indexOf(ch) < 0) {
                    throw new ArquivoJogoException("Mapa " + nomeArquivo + ": caractere inválido '" + ch + "'.");
                }
                if (ch == 'S' && dificuldade == Jogo.FACIL) {
                    ch = '.'; // nivel facil nao tem sabotador
                }
                if (ch == 'P') {
                    jogadores++;
                }
                grade[l][c] = ch;
            }
        }
        if (jogadores != 1) {
            throw new ArquivoJogoException("Mapa " + nomeArquivo + ": precisa ter exatamente um jogador (P).");
        }
        return grade;
    }
}
