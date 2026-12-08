import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;

// Ranking dos 10 jogadores que concluiram a fase no menor tempo.
// Fica salvo no arquivo externo ranking.csv (valores separados por ponto-e-virgula).
public class Ranking {
    public static final int MAXIMO = 10;

    private Path caminho;
    private ArrayList<RegistroRanking> registros = new ArrayList<RegistroRanking>();

    public Ranking(String arquivo) {
        caminho = Path.of(arquivo);
        carregar();
    }

    public void carregar() {
        registros.clear();
        if (!Files.exists(caminho)) {
            return;
        }
        String texto;
        try {
            texto = Files.readString(caminho);
        } catch (IOException e) {
            System.err.println("Não foi possível ler o ranking: " + e.getMessage());
            return;
        }
        for (String linha : texto.split("\n")) {
            if (linha.isBlank()) {
                continue;
            }
            String[] col = linha.strip().split(";");
            // validacao: ignora a linha se nao tiver as 5 partes esperadas
            if (col.length < 5) {
                System.err.println("Linha do ranking ignorada: " + linha);
                continue;
            }
            try {
                registros.add(new RegistroRanking(col[0], Long.parseLong(col[1]), col[2], col[3], col[4]));
            } catch (NumberFormatException e) {
                System.err.println("Linha do ranking ignorada: " + linha);
            }
        }
        Collections.sort(registros);
    }

    public void salvar() throws ArquivoJogoException {
        StringBuilder sb = new StringBuilder();
        for (RegistroRanking r : registros) {
            sb.append(r.paraCsv()).append("\n");
        }
        try {
            Files.writeString(caminho, sb.toString());
        } catch (IOException e) {
            throw new ArquivoJogoException("Não foi possível salvar o ranking.");
        }
    }

    // Registra uma vitoria. Devolve a posicao alcancada (1 a 10) ou 0 se nao entrou no top 10.
    public int adicionar(Jogo jogo) throws ArquivoJogoException {
        String nome = jogo.getNome().replace(";", ",");
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        RegistroRanking novo = new RegistroRanking(nome, jogo.getTempoMs(), jogo.getDificuldadeTexto(), jogo.getNomeMapa(), data);
        registros.add(novo);
        Collections.sort(registros);
        while (registros.size() > MAXIMO) {
            registros.remove(registros.size() - 1);
        }
        salvar();
        return registros.indexOf(novo) + 1;
    }

    public ArrayList<RegistroRanking> getRegistros() {
        return registros;
    }
}
