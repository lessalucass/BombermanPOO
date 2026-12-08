import java.awt.Color;
import java.awt.Graphics2D;

public class Bomba extends Entidade {
    // A bomba detona 5 segundos depois de plantada (em milissegundos).
    public static final int TEMPO_MS = 5000;

    private int restanteMs;
    private int raio;

    public Bomba(int linha, int coluna, int raio) {
        super(linha, coluna);
        this.raio = raio;
        this.restanteMs = TEMPO_MS;
    }

    // Chamado pela thread TemporizadorBomba a cada "tique" do relogio.
    public void descontar(long ms) {
        restanteMs -= (int) ms;
    }

    public boolean pronta() {
        return restanteMs <= 0;
    }

    // Usado na reacao em cadeia: uma explosao que atinge a bomba faz ela explodir na hora.
    public void detonarAgora() {
        restanteMs = 0;
    }

    // O sabotador so consegue desarmar a bomba na primeira metade do tempo.
    public boolean desarmavel() {
        return restanteMs > TEMPO_MS / 2;
    }

    public int segundosRestantes() {
        return (restanteMs + 999) / 1000; // arredonda para cima: 4200 ms -> 5 s
    }

    public int getRaio() {
        return raio;
    }

    @Override
    public char simbolo() {
        return 'B';
    }

    // bola preta com os segundos que faltam escritos no meio
    @Override
    public void desenhar(Graphics2D g, int x, int y, int tam) {
        g.setColor(Color.BLACK);
        g.fillOval(x + 4, y + 4, tam - 8, tam - 8);
        g.setColor(Color.WHITE);
        g.drawString("" + segundosRestantes(), x + tam / 2 - 3, y + tam / 2 + 5);
    }
}
