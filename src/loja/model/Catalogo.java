package loja.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class Catalogo {
    private final List<Produto> produtos = new ArrayList<>();

    public Produto cadastrar(String nome, BigDecimal preco, int estoque) {
        Produto produto = new Produto(nome, preco, estoque);
        produtos.add(produto);
        return produto;
    }

    public List<Produto> produtos() {
        return List.copyOf(produtos);
    }

    public void atualizar(Produto produto, String nome, BigDecimal preco, int estoque) {
        verificarCadastro(produto);
        produto.atualizar(nome, preco, estoque);
    }

    public void excluir(Produto produto) {
        verificarCadastro(produto);
        produtos.remove(produto);
    }

    void verificarCadastro(Produto produto) {
        if (!produtos.contains(produto)) {
            throw new IllegalArgumentException("Produto não cadastrado na loja.");
        }
    }
}
