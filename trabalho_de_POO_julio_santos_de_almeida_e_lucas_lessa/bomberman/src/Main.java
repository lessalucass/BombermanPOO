import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // a interface grafica deve ser criada na thread do Swing (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new JanelaPrincipal().setVisible(true);
            }
        });
    }
}
