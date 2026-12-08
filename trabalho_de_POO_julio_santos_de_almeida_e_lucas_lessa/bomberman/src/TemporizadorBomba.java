// Thread do fusivel de UMA bomba. Varias bombas = varias threads contando ao mesmo tempo.
// Enquanto o jogo esta pausado o tempo da bomba nao e descontado.
public class TemporizadorBomba extends Thread {
    private static final int TIQUE_MS = 100;

    private Jogo jogo;
    private Bomba bomba;

    public TemporizadorBomba(Jogo jogo, Bomba bomba) {
        super("Bomba-" + bomba.getLinha() + "-" + bomba.getColuna());
        this.jogo = jogo;
        this.bomba = bomba;
    }

    @Override
    public void run() {
        long ultimo = System.currentTimeMillis();
        // termina quando a bomba explode ou quando o sabotador a desarma
        while (jogo.ativo() && jogo.bombaAtiva(bomba)) {
            try {
                Thread.sleep(TIQUE_MS);
            } catch (InterruptedException e) {
                return;
            }
            long agora = System.currentTimeMillis();
            long passou = agora - ultimo;
            ultimo = agora;
            if (!jogo.isPausado()) {
                jogo.contarBomba(bomba, passou);
            }
        }
    }
}
