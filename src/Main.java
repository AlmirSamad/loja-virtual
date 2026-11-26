import javax.swing.SwingUtilities;
import loja.ui.JanelaLoja;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaLoja().exibir());
    }
}
