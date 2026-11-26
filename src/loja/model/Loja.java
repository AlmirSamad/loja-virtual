package loja.model;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

public final class Loja {
    private final Catalogo catalogo = new Catalogo();
    private final Queue<Pedido> pendentes = new ArrayDeque<>();
    private final List<ObservadorPedido> observadores = new ArrayList<>();
    private int proximoNumero = 1;

    public Loja() {
        catalogo.cadastrar("Computador", new BigDecimal("3500.00"), 1);
    }

    public Catalogo catalogo() {
        return catalogo;
    }

    public void cadastrarObservador(ObservadorPedido observador) {
        observadores.add(observador);
    }

    public Pedido realizarPedido(Carrinho carrinho, Frete frete) {
        if (carrinho.estaVazio()) {
            throw new IllegalArgumentException("Adicione um produto ao carrinho.");
        }

        var quantidades = carrinho.itens();
        List<ItemPedido> itens = new ArrayList<>();
        for (var entrada : quantidades.entrySet()) {
            Produto produto = entrada.getKey();
            int quantidade = entrada.getValue();
            catalogo.verificarCadastro(produto);
            if (quantidade > produto.estoque()) {
                throw new IllegalStateException("Estoque insuficiente para " + produto.nome() + ".");
            }
            itens.add(new ItemPedido(produto.nome(), quantidade, produto.preco()));
        }

        BigDecimal total = frete.calcularTotal(carrinho.subtotal());
        quantidades.forEach(Produto::baixarEstoque);
        Pedido pedido = new Pedido(proximoNumero++, itens, total);
        pendentes.add(pedido);
        notificar(pedido);
        return pedido;
    }

    public Pedido proximoPedido() {
        return pendentes.peek();
    }

    public void avancarStatus() {
        Pedido pedido = proximoPedido();
        if (pedido == null) {
            return;
        }

        pedido.avancarStatus();
        if (pedido.status() == StatusPedido.ENTREGUE) {
            pendentes.remove();
        }
        notificar(pedido);
    }

    private void notificar(Pedido pedido) {
        Iterator<ObservadorPedido> iterator = List.copyOf(observadores).iterator();
        while (iterator.hasNext()) {
            iterator.next().statusAlterado(pedido);
        }
    }
}
