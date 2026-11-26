package loja.model;

public enum StatusPedido {
    RECEBIDO("Recebido"),
    EM_PROCESSAMENTO("Em processamento"),
    ENVIADO("Enviado"),
    ENTREGUE("Entregue");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
