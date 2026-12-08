import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

// Salva e carrega o jogo inteiro (objeto Jogo) em arquivos .sav dentro da pasta "saves".
public class Arquivos {
    public static final String PASTA = "saves";

    public static void salvar(Jogo jogo, String nome) throws ArquivoJogoException {
        new File(PASTA).mkdirs();
        // synchronized: nenhuma thread pode mexer no jogo enquanto ele e gravado
        synchronized (jogo) {
            try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(arquivo(nome)))) {
                saida.writeObject(jogo);
            } catch (IOException e) {
                throw new ArquivoJogoException("Não foi possível salvar o jogo.");
            }
        }
    }

    public static Jogo carregar(String nome) throws ArquivoJogoException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo(nome)))) {
            return (Jogo) entrada.readObject();
        } catch (FileNotFoundException e) {
            throw new ArquivoJogoException("Jogo salvo não encontrado: " + nome);
        } catch (IOException | ClassNotFoundException e) {
            throw new ArquivoJogoException("O arquivo não é um jogo salvo válido.");
        }
    }

    // nomes dos jogos salvos (sem o .sav) para mostrar na lista de escolha
    public static String[] listarSalvos() {
        ArrayList<String> nomes = new ArrayList<String>();
        File[] arquivos = new File(PASTA).listFiles();
        if (arquivos != null) {
            for (File f : arquivos) {
                if (f.getName().endsWith(".sav")) {
                    nomes.add(f.getName().replace(".sav", ""));
                }
            }
        }
        return nomes.toArray(new String[0]);
    }

    private static File arquivo(String nome) {
        return new File(PASTA, nome + ".sav");
    }
}
