package loja.ui;

import java.text.NumberFormat;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import loja.ObservadorPedido;
import loja.Pedido;

final class NotificacaoPedido implements ObservadorPedido {
    private final String destinatario;
    private final NumberFormat moeda;
    private final Consumer<String> registrar;

    NotificacaoPedido(String destinatario, NumberFormat moeda, Consumer<String> registrar) {
        this.destinatario = destinatario;
        this.moeda = moeda;
        this.registrar = registrar;
    }

    @Override
    public void statusAlterado(Pedido pedido) {
        String itens = pedido.itens().stream()
            .map(item -> item.quantidade() + " × " + item.nome())
            .collect(Collectors.joining(", "));
        registrar.accept(destinatario + " — Pedido #" + pedido.numero() + " (" + itens
            + "): " + pedido.status() + " (" + moeda.format(pedido.total()) + ")");
    }
}
