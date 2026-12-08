// Uma linha do ranking. No arquivo ranking.csv fica assim:
//   nome;tempoMs;dificuldade;mapa;data
public class RegistroRanking implements Comparable<RegistroRanking> {
    private String nome;
    private long tempoMs;
    private String dificuldade;
    private String mapa;
    private String data;

    public RegistroRanking(String nome, long tempoMs, String dificuldade, String mapa, String data) {
        this.nome = nome;
        this.tempoMs = tempoMs;
        this.dificuldade = dificuldade;
        this.mapa = mapa;
        this.data = data;
    }

    public String getNome() {
        return nome;
    }

    public long getTempoMs() {
        return tempoMs;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public String getMapa() {
        return mapa;
    }

    public String getData() {
        return data;
    }

    public String paraCsv() {
        return nome + ";" + tempoMs + ";" + dificuldade + ";" + mapa + ";" + data;
    }

    // ordena pelo menor tempo: quem concluiu mais rapido fica em primeiro
    @Override
    public int compareTo(RegistroRanking outro) {
        return Long.compare(tempoMs, outro.tempoMs);
    }
}
