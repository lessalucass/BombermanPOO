// Thread "controladora" da partida: conta o tempo (usado no ranking),
// apaga o fogo das explosoes e pede para a tela ser redesenhada ~20 vezes por segundo.
public class RelogioJogo extends Thread {
    private static final int TIQUE_MS = 50;

    private Jogo jogo;

    public RelogioJogo(Jogo jogo) {
        super("Relogio");
        this.jogo = jogo;
    }

    @Override
    public void run() {
        long ultimo = System.currentTimeMillis();
        while (jogo.ativo()) {
            try {
                Thread.sleep(TIQUE_MS);
            } catch (InterruptedException e) {
                return;
            }
            long agora = System.currentTimeMillis();
            jogo.tique(agora - ultimo);
            ultimo = agora;
        }
    }
}
