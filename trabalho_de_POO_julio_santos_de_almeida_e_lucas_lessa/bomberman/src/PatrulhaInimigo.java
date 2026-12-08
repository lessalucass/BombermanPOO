// Thread que controla a patrulha de UM inimigo. Cada inimigo do mapa tem a sua.
// A velocidade de cada tipo de inimigo vem do Thread.sleep(inimigo.getIntervalo()).
public class PatrulhaInimigo extends Thread {
    private Jogo jogo;
    private Inimigo inimigo;

    public PatrulhaInimigo(Jogo jogo, Inimigo inimigo) {
        super("Patrulha-" + inimigo.simbolo());
        this.jogo = jogo;
        this.inimigo = inimigo;
    }

    @Override
    public void run() {
        while (jogo.ativo() && jogo.inimigoVivo(inimigo)) {
            try {
                Thread.sleep(inimigo.getIntervalo());
            } catch (InterruptedException e) {
                return; // o jogo terminou
            }
            if (!jogo.isPausado()) {
                jogo.moverInimigo(inimigo);
            }
        }
    }
}
