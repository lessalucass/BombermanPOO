import java.io.Serializable;
import java.util.ArrayList;

// Controla a partida em tempo real.
// Varias threads mexem no mesmo Tabuleiro ao mesmo tempo (uma por inimigo, uma por bomba,
// o relogio e a thread da janela, que trata o teclado). Por isso todo metodo que le ou altera
// o tabuleiro e "synchronized": so uma thread por vez entra, as outras esperam a vez.
public class Jogo implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int FACIL = 1;
    public static final int DIFICIL = 2;

    public static final int EM_ANDAMENTO = 0;
    public static final int VITORIA = 1;
    public static final int DERROTA = 2;
    public static final int ENCERRADO = 3;

    public static final int PASSO_JOGADOR_MS = 130;   // intervalo minimo entre dois passos do jogador
    public static final int INVULNERAVEL_MS = 2000;   // tempo protegido depois de perder uma vida

    private String nome;
    private int dificuldade;
    private String nomeMapa;
    private char[][] gradeInicial;
    private ArrayList<Item> itensIniciais;

    private Tabuleiro tabuleiro;
    private int inicioLinha;
    private int inicioColuna;
    private long tempoMs;            // tempo de jogo, sem contar as pausas
    private long invulneravelAte;
    private int dicasUsadas;
    private volatile int estado;
    private volatile boolean pausado;
    private ArrayList<String> mensagens = new ArrayList<String>();

    // "transient": threads e a janela nao sao gravadas no arquivo .sav
    private transient ArrayList<Thread> threads;
    private transient OuvinteJogo ouvinte;
    private transient long ultimoPasso;

    public Jogo(String nome, int dificuldade, String nomeMapa, char[][] grade) {
        this.nome = nome;
        this.dificuldade = dificuldade;
        this.nomeMapa = nomeMapa;
        this.gradeInicial = grade;
        this.itensIniciais = GeradorFase.sortearItens(gradeInicial);
        montar();
    }

    // "Reiniciar Jogo": mesmo jogador, mesmo mapa e mesmos itens escondidos
    public Jogo(Jogo anterior) {
        this.nome = anterior.nome;
        this.dificuldade = anterior.dificuldade;
        this.nomeMapa = anterior.nomeMapa;
        this.gradeInicial = anterior.gradeInicial;
        this.itensIniciais = anterior.itensIniciais;
        montar();
    }

    // Novo jogo: sorteia um mapa (arquivo de texto) da dificuldade escolhida
    public static Jogo criar(String nome, int dificuldade) throws ArquivoJogoException {
        String arquivo = CarregadorMapa.sortear(dificuldade);
        if (arquivo == null) {
            return new Jogo(nome, dificuldade, "aleatório", GeradorFase.gerarAleatorio(dificuldade));
        }
        char[][] grade = CarregadorMapa.carregar(arquivo, dificuldade);
        return new Jogo(nome, dificuldade, arquivo.replace(".txt", ""), grade);
    }

    private void montar() {
        tabuleiro = new Tabuleiro(gradeInicial);
        for (Item it : itensIniciais) {
            tabuleiro.adicionarItem(new Item(it.getTipo(), it.getLinha(), it.getColuna()));
        }
        inicioLinha = tabuleiro.getJogador().getLinha();
        inicioColuna = tabuleiro.getJogador().getColuna();
        estado = EM_ANDAMENTO;
        pausado = false;
        tempoMs = 0;
    }

    // ---------------------------------------------------------------- threads

    // Cria e inicia todas as threads da partida (tambem usado depois de carregar um jogo salvo).
    public synchronized void iniciar(OuvinteJogo ouvinte) {
        this.ouvinte = ouvinte;
        threads = new ArrayList<Thread>();
        for (Inimigo i : tabuleiro.getInimigos()) {
            iniciarThread(new PatrulhaInimigo(this, i));
        }
        for (Bomba b : tabuleiro.getBombas()) {
            iniciarThread(new TemporizadorBomba(this, b));
        }
        iniciarThread(new RelogioJogo(this));
    }

    private void iniciarThread(Thread t) {
        t.setDaemon(true); // nao impede o programa de fechar
        threads.add(t);
        t.start();
    }

    private void terminar(int novoEstado) {
        if (estado != EM_ANDAMENTO) {
            return;
        }
        estado = novoEstado;
        pausado = false;
        // acorda as threads que estao dormindo para que terminem logo
        if (threads != null) {
            for (Thread t : threads) {
                if (t != Thread.currentThread()) {
                    t.interrupt();
                }
            }
        }
        if (ouvinte != null) {
            ouvinte.jogoTerminou(novoEstado);
        }
    }

    // "Sair" durante a partida
    public synchronized void encerrar() {
        terminar(ENCERRADO);
    }

    public boolean ativo() {
        return estado == EM_ANDAMENTO;
    }

    public boolean isPausado() {
        return pausado;
    }

    public synchronized void setPausado(boolean pausado) {
        if (ativo()) {
            this.pausado = pausado;
            avisar();
        }
    }

    public synchronized void alternarPausa() {
        setPausado(!pausado);
    }

    private void avisar() {
        if (ouvinte != null) {
            ouvinte.jogoAtualizado();
        }
    }

    // ---------------------------------------------------- chamado pelas threads

    // RelogioJogo: passa o tempo, apaga o fogo e confere quem esta no fogo
    public synchronized void tique(long ms) {
        if (!ativo()) {
            return;
        }
        if (!pausado) {
            tempoMs += ms;
            tabuleiro.atualizarFogo(ms);
            ArrayList<Inimigo> inimigos = tabuleiro.getInimigos();
            for (int i = inimigos.size() - 1; i >= 0; i--) {
                Inimigo in = inimigos.get(i);
                if (tabuleiro.emFogo(in.getLinha(), in.getColuna())) {
                    inimigos.remove(i);
                    mensagens.add("Um inimigo foi eliminado!");
                }
            }
            Jogador j = tabuleiro.getJogador();
            if (tabuleiro.emFogo(j.getLinha(), j.getColuna())) {
                perderVida("Você foi atingido por uma explosão!");
            } else if (tabuleiro.inimigoEm(j.getLinha(), j.getColuna()) != null) {
                perderVida("Um inimigo te pegou!");
            }
            verificarItem(false);
        }
        avisar();
    }

    // PatrulhaInimigo: um passo de um inimigo
    public synchronized void moverInimigo(Inimigo inimigo) {
        if (!ativo() || pausado || !tabuleiro.getInimigos().contains(inimigo)) {
            return;
        }
        inimigo.mover(tabuleiro);
        if (tabuleiro.emFogo(inimigo.getLinha(), inimigo.getColuna())) {
            tabuleiro.removerInimigo(inimigo);
            mensagens.add("Um inimigo entrou no fogo!");
        } else if (tabuleiro.getJogador().estaEm(inimigo.getLinha(), inimigo.getColuna())) {
            perderVida("Um inimigo te pegou!");
        }
        avisar();
    }

    public synchronized boolean inimigoVivo(Inimigo inimigo) {
        return tabuleiro.getInimigos().contains(inimigo);
    }

    // TemporizadorBomba: desconta o tempo da bomba e explode quando chegar a zero
    public synchronized void contarBomba(Bomba bomba, long ms) {
        if (!ativo() || pausado || !tabuleiro.getBombas().contains(bomba)) {
            return;
        }
        bomba.descontar(ms);
        if (bomba.pronta()) {
            explodir(bomba);
        }
    }

    public synchronized boolean bombaAtiva(Bomba bomba) {
        return tabuleiro.getBombas().contains(bomba);
    }

    private void explodir(Bomba bomba) {
        tabuleiro.removerBomba(bomba);
        int antes = tabuleiro.getInimigos().size();
        tabuleiro.detonar(bomba.getLinha(), bomba.getColuna(), bomba.getRaio());
        int mortos = antes - tabuleiro.getInimigos().size();
        if (mortos > 0) {
            mensagens.add(mortos + " inimigo(s) eliminado(s)!");
        }
        verificarJogadorAtingido();
        avisar();
    }

    // ------------------------------------------------- acoes do jogador (teclado)

    public synchronized void moverJogador(int direcao) throws MovimentoInvalidoException {
        if (!ativo() || pausado) {
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora - ultimoPasso < PASSO_JOGADOR_MS) {
            return; // tecla segurada: limita a velocidade do jogador
        }
        int[] d = Tabuleiro.DIRECOES[direcao];
        Jogador j = tabuleiro.getJogador();
        int nl = j.getLinha() + d[0];
        int nc = j.getColuna() + d[1];
        if (!tabuleiro.dentro(nl, nc)) {
            throw new MovimentoInvalidoException("Você não pode sair do mapa.");
        }
        Obstaculo o = tabuleiro.obstaculoEm(nl, nc);
        if (o != null && o.explodeAoToque()) {
            ultimoPasso = agora;
            o.sofrerExplosao(tabuleiro);
            verificarJogadorAtingido();
            avisar();
            return;
        }
        if (o != null) {
            throw new MovimentoInvalidoException("Tem um obstáculo no caminho.");
        }
        if (tabuleiro.bombaEm(nl, nc) != null) {
            throw new MovimentoInvalidoException("Tem uma bomba no caminho.");
        }
        ultimoPasso = agora;
        j.setPosicao(nl, nc);
        if (tabuleiro.emFogo(nl, nc)) {
            perderVida("Você entrou no fogo!");
        } else if (tabuleiro.inimigoEm(nl, nc) != null) {
            perderVida("Você encostou em um inimigo!");
        } else {
            verificarItem(true);
        }
        avisar();
    }

    public synchronized void plantarBomba() throws LimiteDeBombaAtingidoException {
        if (!ativo() || pausado) {
            return;
        }
        Jogador j = tabuleiro.getJogador();
        if (tabuleiro.getBombas().size() >= j.getBombasSimultaneas()) {
            throw new LimiteDeBombaAtingidoException("Você já plantou o máximo de bombas (" + j.getBombasSimultaneas() + ").");
        }
        if (tabuleiro.bombaEm(j.getLinha(), j.getColuna()) != null) {
            throw new LimiteDeBombaAtingidoException("Já existe uma bomba aqui.");
        }
        Bomba b = new Bomba(j.getLinha(), j.getColuna(), j.getRaioExplosao());
        tabuleiro.adicionarBomba(b);
        iniciarThread(new TemporizadorBomba(this, b)); // cada bomba tem a sua propria thread
        mensagens.add("Bomba plantada! Ela explode em " + (Bomba.TEMPO_MS / 1000) + " segundos.");
        avisar();
    }

    public synchronized String pedirDica() {
        if (dicasUsadas >= 3) {
            return "Suas 3 dicas já acabaram.";
        }
        dicasUsadas++;
        Jogador j = tabuleiro.getJogador();
        String resposta = "Nenhum power-up escondido por perto.";
        if (tabuleiro.temPowerUpEscondidoPerto(j.getLinha(), j.getColuna())) {
            resposta = "Tem um power-up escondido por perto!";
        }
        return resposta + " (dicas restantes: " + (3 - dicasUsadas) + ")";
    }

    // ------------------------------------------------------------------ regras

    private void verificarJogadorAtingido() {
        if (tabuleiro.isJogadorAtingido()) {
            tabuleiro.setJogadorAtingido(false);
            perderVida("Você foi atingido por uma explosão!");
        }
    }

    private void verificarItem(boolean avisarSaida) {
        Jogador j = tabuleiro.getJogador();
        Item item = tabuleiro.itemVisivelEm(j.getLinha(), j.getColuna());
        if (item == null) {
            return;
        }
        if (item.getTipo() == Item.RAIO) {
            j.setRaioExplosao(j.getRaioExplosao() + 1);
            tabuleiro.removerItem(item);
            mensagens.add("Power-up: o raio da explosão aumentou!");
        } else if (item.getTipo() == Item.BOMBA) {
            j.setBombasSimultaneas(j.getBombasSimultaneas() + 1);
            tabuleiro.removerItem(item);
            mensagens.add("Power-up: você pode plantar mais uma bomba!");
        } else if (tabuleiro.getInimigos().size() == 0) {
            terminar(VITORIA);
        } else if (avisarSaida) {
            mensagens.add("Achou a saída, mas ainda restam " + tabuleiro.getInimigos().size() + " inimigo(s)!");
        }
    }

    private void perderVida(String motivo) {
        if (tempoMs < invulneravelAte) {
            return;
        }
        mensagens.addAll(tabuleiro.getEventos());
        tabuleiro.getEventos().clear();
        Jogador j = tabuleiro.getJogador();
        int vidas = j.getVidas() - 1;
        j.setVidas(vidas);
        mensagens.add(motivo + " Vidas restantes: " + vidas);
        if (vidas <= 0) {
            terminar(DERROTA);
            return;
        }
        // volta para o ponto de partida e fica invulneravel por um tempo
        tabuleiro.removerObstaculo(inicioLinha, inicioColuna);
        j.setPosicao(inicioLinha, inicioColuna);
        invulneravelAte = tempoMs + INVULNERAVEL_MS;
    }

    // ---------------------------------------------------- consultas da janela

    public synchronized ArrayList<String> pegarMensagens() {
        ArrayList<String> saida = new ArrayList<String>();
        saida.addAll(mensagens);
        saida.addAll(tabuleiro.getEventos());
        mensagens.clear();
        tabuleiro.getEventos().clear();
        return saida;
    }

    public synchronized boolean invulneravel() {
        return tempoMs < invulneravelAte;
    }

    // Usado pelo PainelTabuleiro: ele desenha dentro de synchronized(jogo)
    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public synchronized int getVidas() {
        return tabuleiro.getJogador().getVidas();
    }

    public synchronized String getBombasTexto() {
        Jogador j = tabuleiro.getJogador();
        return tabuleiro.getBombas().size() + "/" + j.getBombasSimultaneas();
    }

    public synchronized int getRaio() {
        return tabuleiro.getJogador().getRaioExplosao();
    }

    public synchronized int getQuantidadeInimigos() {
        return tabuleiro.getInimigos().size();
    }

    public synchronized long getTempoMs() {
        return tempoMs;
    }

    public synchronized int getDicasRestantes() {
        return 3 - dicasUsadas;
    }

    public int getEstado() {
        return estado;
    }

    public String getNome() {
        return nome;
    }

    public int getDificuldade() {
        return dificuldade;
    }

    public String getDificuldadeTexto() {
        return dificuldade == FACIL ? "Fácil" : "Difícil";
    }

    public String getNomeMapa() {
        return nomeMapa;
    }

    public static String formatarTempo(long ms) {
        long minutos = ms / 60000;
        long segundos = (ms / 1000) % 60;
        long decimos = (ms / 100) % 10;
        return String.format("%02d:%02d.%d", minutos, segundos, decimos);
    }
}
