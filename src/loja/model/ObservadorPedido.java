package loja.model;

@FunctionalInterface
public interface ObservadorPedido {
    void statusAlterado(Pedido pedido);
}
