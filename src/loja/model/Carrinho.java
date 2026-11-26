package loja.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Carrinho {
    private final Map<Produto, Integer> itens = new LinkedHashMap<>();

    public int quantidade(Produto produto) {
        return itens.getOrDefault(produto, 0);
    }

    public boolean podeAdicionar(Produto produto) {
        return produto != null && quantidade(produto) < produto.estoque();
    }

    public boolean adicionar(Produto produto) {
        if (!podeAdicionar(produto)) {
            return false;
        }
        itens.merge(produto, 1, Integer::sum);
        return true;
    }

    public void removerUnidade(Produto produto) {
        itens.computeIfPresent(produto, (item, quantidade) -> quantidade == 1 ? null : quantidade - 1);
    }

    public void removerProduto(Produto produto) {
        itens.remove(produto);
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    public void limpar() {
        itens.clear();
    }

    public BigDecimal subtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var entrada : itens.entrySet()) {
            subtotal = subtotal.add(entrada.getKey().preco().multiply(BigDecimal.valueOf(entrada.getValue())));
        }
        return subtotal;
    }

    public Map<Produto, Integer> itens() {
        return Collections.unmodifiableMap(itens);
    }
}
