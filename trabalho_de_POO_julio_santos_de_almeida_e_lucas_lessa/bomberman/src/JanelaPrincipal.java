import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// Janela principal do jogo. Usa um CardLayout com duas "telas":
//  - "menu":    botoes Jogar, Ranking e Sair
//  - "partida": barra de status, tabuleiro e botoes da partida
// Implementa OuvinteJogo para ser avisada pelas threads do jogo.
public class JanelaPrincipal extends JFrame implements ActionListener, OuvinteJogo {
    private static final String TELA_MENU = "menu";
    private static final String TELA_PARTIDA = "partida";
    private static final String BARRA_JOGANDO = "jogando";
    private static final String BARRA_FIM = "fim";

    private Jogo jogo;
    private Ranking ranking = new Ranking("ranking.csv");
    private String ultimoNome = "";
    private boolean fimTratado;
    private volatile boolean atualizacaoPendente;

    private CardLayout cartoes = new CardLayout();
    private JPanel telas = new JPanel(cartoes);
    private CardLayout cartoesBarra = new CardLayout();
    private JPanel barraInferior = new JPanel(cartoesBarra);
    private PainelTabuleiro painel = new PainelTabuleiro();

    // tela de menu
    private JButton btJogar;
    private JButton btRanking;
    private JButton btSair;

    // barra de status da partida
    private JLabel lbJogador = new JLabel();
    private JLabel lbVidas = new JLabel();
    private JLabel lbBombas = new JLabel();
    private JLabel lbRaio = new JLabel();
    private JLabel lbInimigos = new JLabel();
    private JLabel lbTempo = new JLabel();
    private JLabel lbDicas = new JLabel();
    private JLabel lbMensagem = new JLabel(" ");

    // botoes durante a partida
    private JButton btPausar;
    private JButton btBomba;
    private JButton btDica;
    private JButton btSalvar;
    private JButton btSairPartida;

    // botoes no fim da partida
    private JButton btReiniciar;
    private JButton btNovoJogo;
    private JButton btVerRanking;
    private JButton btMenuPrincipal;

    // barra de menus
    private JMenuItem miNovo;
    private JMenuItem miCarregar;
    private JMenuItem miSalvar;
    private JMenuItem miPausar;
    private JMenuItem miReiniciar;
    private JMenuItem miSairPartida;
    private JMenuItem miSairPrograma;
    private JMenuItem miRanking;
    private JMenuItem miDica;
    private JCheckBoxMenuItem miDebug;
    private JMenuItem miControles;
    private JMenuItem miSobre;

    public JanelaPrincipal() {
        super("Bomberman POO");
        setJMenuBar(criarMenus());
        telas.add(criarTelaMenu(), TELA_MENU);
        telas.add(criarTelaPartida(), TELA_PARTIDA);
        setContentPane(telas);

        configurarTeclado();

        // o X da janela passa pelas mesmas opcoes do botao Sair
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sairDoPrograma();
            }
        });

        atualizarMenus();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------- montagem

    private JMenuBar criarMenus() {
        JMenuBar barra = new JMenuBar();

        JMenu menuJogo = new JMenu("Jogo");
        miNovo = item(menuJogo, "Novo Jogo...", KeyEvent.VK_N);
        miCarregar = item(menuJogo, "Carregar Jogo...", KeyEvent.VK_O);
        miSalvar = item(menuJogo, "Salvar Jogo...", KeyEvent.VK_S);
        menuJogo.addSeparator();
        miPausar = item(menuJogo, "Pausar / Continuar   (P)", 0);
        miReiniciar = item(menuJogo, "Reiniciar Jogo", KeyEvent.VK_R);
        miSairPartida = item(menuJogo, "Sair da Partida", 0);
        menuJogo.addSeparator();
        miSairPrograma = item(menuJogo, "Sair do Programa", KeyEvent.VK_Q);

        JMenu menuRanking = new JMenu("Ranking");
        miRanking = item(menuRanking, "Top 10 (menor tempo)", 0);

        JMenu menuAjuda = new JMenu("Ajuda");
        miDica = item(menuAjuda, "Pedir Dica", 0);
        miDebug = new JCheckBoxMenuItem("Modo DEBUG (mostrar escondidos)");
        miDebug.addActionListener(this);
        menuAjuda.add(miDebug);
        menuAjuda.addSeparator();
        miControles = item(menuAjuda, "Controles", 0);
        miSobre = item(menuAjuda, "Sobre", 0);

        barra.add(menuJogo);
        barra.add(menuRanking);
        barra.add(menuAjuda);
        return barra;
    }

    private JMenuItem item(JMenu menu, String texto, int teclaCtrl) {
        JMenuItem mi = new JMenuItem(texto);
        if (teclaCtrl != 0) {
            mi.setAccelerator(KeyStroke.getKeyStroke(teclaCtrl, InputEvent.CTRL_DOWN_MASK));
        }
        mi.addActionListener(this);
        menu.add(mi);
        return mi;
    }

    private JButton botao(String texto) {
        JButton b = new JButton(texto);
        b.setFocusable(false); // o foco fica sempre no tabuleiro, que recebe as teclas
        b.addActionListener(this);
        return b;
    }

    private JPanel criarTelaMenu() {
        JLabel titulo = new JLabel("BOMBERMAN", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 56));
        titulo.setForeground(new Color(255, 200, 40));
        JLabel subtitulo = new JLabel("Trabalho de Programação Orientada a Objetos - UFPel", SwingConstants.CENTER);
        subtitulo.setForeground(Color.LIGHT_GRAY);

        btJogar = botao("Jogar");
        btRanking = botao("Ranking");
        btSair = botao("Sair");
        JPanel botoes = new JPanel(new GridLayout(3, 1, 0, 12));
        botoes.setOpaque(false);
        for (JButton b : new JButton[] {btJogar, btRanking, btSair}) {
            b.setFont(new Font("SansSerif", Font.BOLD, 20));
            b.setPreferredSize(new Dimension(240, 50));
            botoes.add(b);
        }

        JPanel coluna = new JPanel(new BorderLayout(0, 30));
        coluna.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);
        coluna.add(textos, BorderLayout.NORTH);
        coluna.add(botoes, BorderLayout.CENTER);

        JPanel tela = new JPanel(new GridBagLayout()); // GridBagLayout sem restricoes centraliza
        tela.setBackground(new Color(30, 30, 36));
        tela.setPreferredSize(painel.getPreferredSize());
        tela.add(coluna);
        return tela;
    }

    private JPanel criarTelaPartida() {
        JPanel status = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        for (JLabel l : new JLabel[] {lbJogador, lbVidas, lbBombas, lbRaio, lbInimigos, lbTempo, lbDicas}) {
            l.setFont(new Font("SansSerif", Font.BOLD, 14));
            status.add(l);
        }
        lbVidas.setForeground(new Color(200, 30, 60));

        btPausar = botao("Pausar");
        btBomba = botao("Plantar Bomba (Espaço)");
        btDica = botao("Dica");
        btSalvar = botao("Salvar");
        btSairPartida = botao("Sair");
        JPanel jogando = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        jogando.add(btPausar);
        jogando.add(btBomba);
        jogando.add(btDica);
        jogando.add(btSalvar);
        jogando.add(btSairPartida);

        btReiniciar = botao("Reiniciar Jogo");
        btNovoJogo = botao("Novo Jogo");
        btVerRanking = botao("Ver Ranking");
        btMenuPrincipal = botao("Menu Principal");
        JPanel fim = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        fim.add(btReiniciar);
        fim.add(btNovoJogo);
        fim.add(btVerRanking);
        fim.add(btMenuPrincipal);

        barraInferior.add(jogando, BARRA_JOGANDO);
        barraInferior.add(fim, BARRA_FIM);

        lbMensagem.setBorder(BorderFactory.createEmptyBorder(4, 10, 0, 10));
        lbMensagem.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(lbMensagem, BorderLayout.NORTH);
        sul.add(barraInferior, BorderLayout.CENTER);

        JPanel tela = new JPanel(new BorderLayout());
        tela.add(status, BorderLayout.NORTH);
        tela.add(painel, BorderLayout.CENTER);
        tela.add(sul, BorderLayout.SOUTH);
        return tela;
    }

    // Setas ou WASD movem, Espaco planta bomba, P (ou Esc) pausa
    private void configurarTeclado() {
        painel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (jogo == null || e.isControlDown()) {
                    return;
                }
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) {
                    alternarPausa();
                } else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_B) {
                    plantarBomba();
                } else if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) {
                    mover(Tabuleiro.CIMA);
                } else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) {
                    mover(Tabuleiro.BAIXO);
                } else if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
                    mover(Tabuleiro.ESQUERDA);
                } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
                    mover(Tabuleiro.DIREITA);
                }
            }
        });
        painel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                painel.requestFocusInWindow();
            }
        });
    }

    // ------------------------------------------------------------- eventos

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o == btJogar || o == miNovo || o == btNovoJogo) {
            novoJogo();
        } else if (o == miCarregar) {
            carregarJogo();
        } else if (o == btSalvar || o == miSalvar) {
            salvarJogo(true);
        } else if (o == btPausar || o == miPausar) {
            alternarPausa();
        } else if (o == btBomba) {
            plantarBomba();
        } else if (o == btDica || o == miDica) {
            pedirDica();
        } else if (o == btSairPartida || o == miSairPartida) {
            sairDaPartida();
        } else if (o == btReiniciar || o == miReiniciar) {
            reiniciar();
        } else if (o == btRanking || o == btVerRanking || o == miRanking) {
            mostrarRanking();
        } else if (o == btMenuPrincipal) {
            voltarAoMenu();
        } else if (o == btSair || o == miSairPrograma) {
            sairDoPrograma();
        } else if (o == miDebug) {
            painel.setDebug(miDebug.isSelected());
        } else if (o == miControles) {
            mostrarControles();
        } else if (o == miSobre) {
            JOptionPane.showMessageDialog(this,
                    "Bomberman POO\nJulio Santos de Almeida e Lucas Lessa Duarte\nUFPel - Programação Orientada a Objetos - 2026",
                    "Sobre", JOptionPane.INFORMATION_MESSAGE);
        }
        painel.requestFocusInWindow();
    }

    // Chamado pelas threads do jogo. A tela so pode ser alterada pela thread do Swing (EDT),
    // por isso usamos SwingUtilities.invokeLater, que agenda o codigo para rodar nela.
    @Override
    public void jogoAtualizado() {
        if (atualizacaoPendente) {
            return; // ja tem uma atualizacao na fila
        }
        atualizacaoPendente = true;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                atualizacaoPendente = false;
                atualizarTela();
            }
        });
    }

    @Override
    public void jogoTerminou(int estado) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                tratarFimDeJogo();
            }
        });
    }

    // ------------------------------------------------------------- acoes

    private void novoJogo() {
        boolean estavaPausado = pausarSeAtivo();
        if (jogoAtivo()) {
            int r = JOptionPane.showConfirmDialog(this, "Abandonar a partida atual e começar outra?",
                    "Novo jogo", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                jogo.setPausado(estavaPausado);
                return;
            }
        }
        DialogoNovoJogo dialogo = new DialogoNovoJogo(this, ultimoNome);
        dialogo.setVisible(true); // modal: o codigo so continua quando a janela fecha
        if (dialogo.getOpcao() == DialogoNovoJogo.COMECAR) {
            ultimoNome = dialogo.getNome();
            try {
                iniciarPartida(Jogo.criar(dialogo.getNome(), dialogo.getDificuldade()), false);
                mostrarMensagem("Boa sorte, " + ultimoNome + "! Elimine todos os inimigos e encontre a saída.");
            } catch (ArquivoJogoException ex) {
                erro(ex.getMessage());
            }
        } else if (dialogo.getOpcao() == DialogoNovoJogo.CARREGAR) {
            carregarJogo();
        } else if (jogoAtivo()) {
            jogo.setPausado(estavaPausado);
        }
    }

    private void carregarJogo() {
        String[] salvos = Arquivos.listarSalvos();
        if (salvos.length == 0) {
            JOptionPane.showMessageDialog(this, "Nenhum jogo salvo encontrado na pasta \"" + Arquivos.PASTA + "\".",
                    "Carregar jogo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        boolean estavaPausado = pausarSeAtivo();
        Object escolha = JOptionPane.showInputDialog(this, "Escolha o jogo salvo:", "Carregar jogo",
                JOptionPane.QUESTION_MESSAGE, null, salvos, salvos[0]);
        if (escolha == null) {
            if (jogoAtivo()) {
                jogo.setPausado(estavaPausado);
            }
            return;
        }
        try {
            Jogo carregado = Arquivos.carregar(escolha.toString());
            ultimoNome = carregado.getNome();
            iniciarPartida(carregado, true);
            mostrarMensagem("Jogo \"" + escolha + "\" carregado. Pressione P para continuar.");
        } catch (ArquivoJogoException ex) {
            erro(ex.getMessage());
            if (jogoAtivo()) {
                jogo.setPausado(estavaPausado);
            }
        }
    }

    private void iniciarPartida(Jogo novo, boolean comecarPausado) {
        if (jogoAtivo()) {
            jogo.encerrar(); // para as threads da partida anterior
        }
        jogo = novo;
        fimTratado = false;
        mostrarMensagem(" ");
        painel.setJogo(jogo);
        jogo.setPausado(comecarPausado);
        jogo.iniciar(this); // cria as threads dos inimigos, das bombas e o relogio
        cartoes.show(telas, TELA_PARTIDA);
        cartoesBarra.show(barraInferior, BARRA_JOGANDO);
        atualizarTela();
        atualizarMenus();
        pack();
        painel.requestFocusInWindow();
    }

    private void reiniciar() {
        if (jogo == null) {
            return;
        }
        if (jogoAtivo()) {
            boolean estavaPausado = pausarSeAtivo();
            int r = JOptionPane.showConfirmDialog(this, "Reiniciar a partida do começo (mesmo mapa)?",
                    "Reiniciar", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                jogo.setPausado(estavaPausado);
                return;
            }
        }
        iniciarPartida(new Jogo(jogo), false);
        mostrarMensagem("Partida reiniciada no mapa " + jogo.getNomeMapa() + ".");
    }

    // devolve true se salvou
    private boolean salvarJogo(boolean voltarAoJogo) {
        if (!jogoAtivo()) {
            JOptionPane.showMessageDialog(this, "Não há partida em andamento para salvar.");
            return false;
        }
        boolean estavaPausado = pausarSeAtivo();
        String nome = JOptionPane.showInputDialog(this, "Nome do jogo salvo:", jogo.getNome());
        boolean salvou = false;
        if (nome != null && !nome.isBlank()) {
            nome = nome.trim().replaceAll("[^A-Za-z0-9_\\- ]", "_");
            boolean pode = true;
            for (String s : Arquivos.listarSalvos()) {
                if (s.equals(nome)) {
                    pode = JOptionPane.showConfirmDialog(this, "Já existe um jogo salvo \"" + nome + "\". Substituir?",
                            "Salvar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
                }
            }
            if (pode) {
                try {
                    Arquivos.salvar(jogo, nome);
                    salvou = true;
                    JOptionPane.showMessageDialog(this, "Jogo salvo em " + Arquivos.PASTA + "/" + nome + ".sav");
                } catch (ArquivoJogoException ex) {
                    erro(ex.getMessage());
                }
            }
        }
        if (voltarAoJogo) {
            jogo.setPausado(estavaPausado);
        }
        return salvou;
    }

    private void alternarPausa() {
        if (jogoAtivo()) {
            jogo.alternarPausa();
            atualizarTela();
        }
    }

    private void plantarBomba() {
        if (!jogoAtivo()) {
            return;
        }
        try {
            jogo.plantarBomba();
        } catch (LimiteDeBombaAtingidoException ex) {
            mostrarMensagem(ex.getMessage());
        }
    }

    private void mover(int direcao) {
        if (!jogoAtivo()) {
            return;
        }
        try {
            jogo.moverJogador(direcao);
        } catch (MovimentoInvalidoException ex) {
            mostrarMensagem(ex.getMessage());
        }
    }

    private void pedirDica() {
        if (jogoAtivo()) {
            mostrarMensagem("Dica: " + jogo.pedirDica());
            atualizarTela();
        }
    }

    // "Sair" durante a partida: oferece salvar, encerra e mostra Reiniciar Jogo / Novo Jogo
    private void sairDaPartida() {
        if (!jogoAtivo()) {
            return;
        }
        boolean estavaPausado = pausarSeAtivo();
        String[] opcoes = {"Salvar e sair", "Sair sem salvar", "Cancelar"};
        int r = JOptionPane.showOptionDialog(this, "Deseja salvar a partida antes de sair?", "Sair da partida",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (r == 0 && salvarJogo(false)) {
            jogo.encerrar();
        } else if (r == 1) {
            jogo.encerrar();
        } else {
            jogo.setPausado(estavaPausado);
        }
    }

    private void sairDoPrograma() {
        if (jogoAtivo()) {
            boolean estavaPausado = pausarSeAtivo();
            String[] opcoes = {"Salvar e sair", "Sair sem salvar", "Cancelar"};
            int r = JOptionPane.showOptionDialog(this, "Há uma partida em andamento. Deseja salvar antes de sair?",
                    "Sair", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
            if (r == 0 && salvarJogo(false) || r == 1) {
                fechar();
            } else {
                jogo.setPausado(estavaPausado);
            }
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Deseja realmente sair do jogo?", "Sair", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            fechar();
        }
    }

    private void fechar() {
        if (jogoAtivo()) {
            jogo.encerrar();
        }
        dispose();
        System.exit(0);
    }

    private void voltarAoMenu() {
        cartoes.show(telas, TELA_MENU);
        atualizarMenus();
    }

    private void tratarFimDeJogo() {
        if (jogo == null || jogo.ativo() || fimTratado) {
            return; // aviso atrasado de uma partida antiga
        }
        fimTratado = true;
        String tempo = Jogo.formatarTempo(jogo.getTempoMs());
        if (jogo.getEstado() == Jogo.VITORIA) {
            String detalhe;
            try {
                int posicao = ranking.adicionar(jogo);
                if (posicao > 0) {
                    detalhe = "Tempo " + tempo + "  -  " + posicao + "º lugar no ranking!";
                } else {
                    detalhe = "Tempo " + tempo + "  -  não entrou no top " + Ranking.MAXIMO + ".";
                }
            } catch (ArquivoJogoException ex) {
                detalhe = "Tempo " + tempo;
                erro(ex.getMessage());
            }
            painel.setTextoFim("VOCÊ VENCEU, " + jogo.getNome().toUpperCase() + "!", detalhe);
            mostrarMensagem("Parabéns! Você eliminou todos os inimigos e chegou à saída em " + tempo + ".");
        } else if (jogo.getEstado() == Jogo.DERROTA) {
            painel.setTextoFim("VOCÊ PERDEU!", "Suas vidas acabaram. Tempo de jogo: " + tempo);
            for (String m : jogo.pegarMensagens()) {
                mostrarMensagem(m);
            }
        } else {
            painel.setTextoFim("PARTIDA ENCERRADA", "Escolha Reiniciar Jogo ou Novo Jogo");
            mostrarMensagem("Partida encerrada.");
        }
        cartoesBarra.show(barraInferior, BARRA_FIM);
        atualizarTela();
        atualizarMenus();
    }

    private void mostrarRanking() {
        boolean estavaPausado = pausarSeAtivo();
        ranking.carregar();
        String[] colunas = {"Posição", "Nome", "Tempo", "Dificuldade", "Mapa", "Data"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        ArrayList<RegistroRanking> lista = ranking.getRegistros();
        for (int i = 0; i < lista.size(); i++) {
            RegistroRanking r = lista.get(i);
            modelo.addRow(new Object[] {(i + 1) + "º", r.getNome(), Jogo.formatarTempo(r.getTempoMs()),
                    r.getDificuldade(), r.getMapa(), r.getData()});
        }
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(130);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(620, 24 * Ranking.MAXIMO + 28));
        Object conteudo = rolagem;
        if (lista.isEmpty()) {
            conteudo = "Ninguém concluiu o jogo ainda. Seja o primeiro!";
        }
        JOptionPane.showMessageDialog(this, conteudo, "Ranking - os 10 mais rápidos", JOptionPane.PLAIN_MESSAGE);
        if (jogoAtivo()) {
            jogo.setPausado(estavaPausado);
        }
    }

    private void mostrarControles() {
        JOptionPane.showMessageDialog(this,
                "Setas ou W A S D: andar\n"
                        + "Espaço ou B: plantar bomba (explode em 5 segundos, em cruz)\n"
                        + "P ou Esc: pausar / continuar\n\n"
                        + "C (vermelho): inimigo comum (lento, anda aleatoriamente)\n"
                        + "R (rosa): rastreador (persegue você quando te vê em linha reta)\n"
                        + "S (laranja): sabotador (desarma bombas e esconde armadilhas)\n\n"
                        + "R+ aumenta o raio da explosão, B+ permite mais uma bomba.\n"
                        + "Elimine todos os inimigos e encontre a SAIDA escondida num caixote.\n"
                        + "O ranking guarda os 10 menores tempos de conclusão.",
                "Controles", JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------- auxiliares

    private boolean jogoAtivo() {
        return jogo != null && jogo.ativo();
    }

    // pausa o jogo enquanto uma janela de dialogo esta aberta; devolve o estado anterior
    private boolean pausarSeAtivo() {
        if (!jogoAtivo()) {
            return false;
        }
        boolean estava = jogo.isPausado();
        jogo.setPausado(true);
        atualizarTela();
        return estava;
    }

    private void mostrarMensagem(String texto) {
        lbMensagem.setText(texto);
    }

    private void erro(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void atualizarTela() {
        if (jogo == null) {
            return;
        }
        lbJogador.setText(jogo.getNome() + " (" + jogo.getDificuldadeTexto() + ", " + jogo.getNomeMapa() + ")");
        lbVidas.setText("Vidas: " + "♥".repeat(Math.max(jogo.getVidas(), 0)));
        lbBombas.setText("Bombas: " + jogo.getBombasTexto());
        lbRaio.setText("Raio: " + jogo.getRaio());
        lbInimigos.setText("Inimigos: " + jogo.getQuantidadeInimigos());
        lbTempo.setText("Tempo: " + Jogo.formatarTempo(jogo.getTempoMs()));
        lbDicas.setText("Dicas: " + jogo.getDicasRestantes());
        if (jogo.ativo()) {
            ArrayList<String> msgs = jogo.pegarMensagens();
            if (!msgs.isEmpty()) {
                mostrarMensagem(String.join("   |   ", msgs));
            }
        }
        btPausar.setText(jogo.isPausado() ? "Continuar" : "Pausar");
        painel.repaint();
    }

    private void atualizarMenus() {
        boolean ativo = jogoAtivo();
        miSalvar.setEnabled(ativo);
        miPausar.setEnabled(ativo);
        miSairPartida.setEnabled(ativo);
        miDica.setEnabled(ativo);
        miReiniciar.setEnabled(jogo != null);
    }
}
