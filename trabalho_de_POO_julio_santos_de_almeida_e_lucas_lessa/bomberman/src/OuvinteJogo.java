// Interface que a janela implementa para ser avisada pelo Jogo (que roda em outras threads)
// quando algo muda na partida. Assim o Jogo nao depende de nenhuma classe da interface grafica.
public interface OuvinteJogo {
    void jogoAtualizado();

    void jogoTerminou(int estado);
}
