import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Janela do "Jogar": digitar o nome, escolher a dificuldade ou carregar um jogo salvo.
public class DialogoNovoJogo extends JDialog implements ActionListener {
    public static final int CANCELAR = 0;
    public static final int COMECAR = 1;
    public static final int CARREGAR = 2;

    private JTextField campoNome;
    private JComboBox<String> comboDificuldade;
    private JButton btComecar;
    private JButton btCarregar;
    private JButton btCancelar;
    private int opcao = CANCELAR;

    public DialogoNovoJogo(JFrame dono, String nomeAnterior) {
        super(dono, "Jogar", true); // true = modal: trava a janela principal enquanto aberto

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 8));
        campos.add(new JLabel("Nome do jogador:"));
        campoNome = new JTextField(nomeAnterior, 15);
        campos.add(campoNome);
        campos.add(new JLabel("Dificuldade:"));
        comboDificuldade = new JComboBox<String>(new String[] {"Fácil (sem sabotador)", "Difícil (com sabotador)"});
        campos.add(comboDificuldade);

        JLabel info = new JLabel("O mapa é sorteado entre os arquivos da pasta \"mapas\" da dificuldade escolhida.");
        info.setFont(info.getFont().deriveFont(11f));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btComecar = new JButton("Começar");
        btCarregar = new JButton("Carregar jogo salvo");
        btCancelar = new JButton("Cancelar");
        btComecar.addActionListener(this);
        btCarregar.addActionListener(this);
        btCancelar.addActionListener(this);
        botoes.add(btCarregar);
        botoes.add(btCancelar);
        botoes.add(btComecar);

        JPanel tela = new JPanel(new BorderLayout(10, 10));
        tela.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        tela.add(campos, BorderLayout.NORTH);
        tela.add(info, BorderLayout.CENTER);
        tela.add(botoes, BorderLayout.SOUTH);
        setContentPane(tela);
        getRootPane().setDefaultButton(btComecar); // Enter = Comecar

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btComecar) {
            if (getNome().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite seu nome para entrar no ranking.", "Nome", JOptionPane.WARNING_MESSAGE);
                campoNome.requestFocus();
                return;
            }
            opcao = COMECAR;
        } else if (e.getSource() == btCarregar) {
            opcao = CARREGAR;
        } else {
            opcao = CANCELAR;
        }
        dispose();
    }

    public int getOpcao() {
        return opcao;
    }

    public String getNome() {
        return campoNome.getText().trim().replace(";", ",");
    }

    public int getDificuldade() {
        if (comboDificuldade.getSelectedIndex() == 0) {
            return Jogo.FACIL;
        }
        return Jogo.DIFICIL;
    }
}
