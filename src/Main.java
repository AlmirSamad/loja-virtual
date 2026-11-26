import javax.swing.SwingUtilities;
import loja.controller.LojaController;
import loja.model.Carrinho;
import loja.model.Loja;
import loja.view.JanelaLoja;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LojaController(new Loja(), new Carrinho(), new JanelaLoja()).iniciar());
    }
}
