package loja.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Produto {
    private String nome;
    private BigDecimal preco;
    private int estoque;

    public Produto(String nome, BigDecimal preco, int estoque) {
        atualizar(nome, preco, estoque);
    }

    void atualizar(String nome, BigDecimal preco, int estoque) {
        String nomeValidado = nome.strip();
        if (nomeValidado.isEmpty() || preco.signum() <= 0 || preco.stripTrailingZeros().scale() > 2 || estoque < 0) {
            throw new IllegalArgumentException("Informe um nome, um preço positivo com até duas casas decimais e um estoque não negativo.");
        }
        this.nome = nomeValidado;
        this.preco = preco.setScale(2, RoundingMode.UNNECESSARY);
        this.estoque = estoque;
    }

    public String nome() {
        return nome;
    }

    public BigDecimal preco() {
        return preco;
    }

    public int estoque() {
        return estoque;
    }

    void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > estoque) {
            throw new IllegalStateException("Estoque insuficiente para " + nome + ".");
        }
        estoque -= quantidade;
    }

    @Override
    public String toString() {
        return nome;
    }
}
