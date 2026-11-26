package loja.model;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Stack;

public final class Pedido {
    private final int numero;
    private final List<ItemPedido> itens;
    private final BigDecimal total;
    private final Stack<StatusPedido> historico = new Stack<>();

    Pedido(int numero, List<ItemPedido> itens, BigDecimal total) {
        this.numero = numero;
        this.itens = List.copyOf(itens);
        this.total = total;
        historico.push(StatusPedido.RECEBIDO);
    }

    public int numero() {
        return numero;
    }

    public BigDecimal total() {
        return total;
    }

    public List<ItemPedido> itens() {
        return itens;
    }

    public StatusPedido status() {
        return historico.peek();
    }

    public Iterator<StatusPedido> historico() {
        return List.copyOf(historico).iterator();
    }

    void avancarStatus() {
        StatusPedido novoStatus = switch (status()) {
            case RECEBIDO -> StatusPedido.EM_PROCESSAMENTO;
            case EM_PROCESSAMENTO -> StatusPedido.ENVIADO;
            case ENVIADO -> StatusPedido.ENTREGUE;
            case ENTREGUE -> throw new IllegalStateException("Pedido já entregue");
        };
        historico.push(novoStatus);
    }
}
