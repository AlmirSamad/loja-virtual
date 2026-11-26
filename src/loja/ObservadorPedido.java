package loja;

@FunctionalInterface
public interface ObservadorPedido {
    void statusAlterado(Pedido pedido);
}
