package loja.controller;

import java.math.BigDecimal;
import loja.model.Carrinho;
import loja.model.Frete;
import loja.model.FreteExpresso;
import loja.model.FreteNormal;
import loja.model.Loja;
import loja.model.Pedido;
import loja.model.Produto;
import loja.view.JanelaLoja;

public final class LojaController {
    private final Loja loja;
    private final Carrinho carrinho;
    private final JanelaLoja janela;
    private final Frete freteNormal = new FreteNormal();
    private final Frete freteExpresso = new FreteExpresso();

    public LojaController(Loja loja, Carrinho carrinho, JanelaLoja janela) {
        this.loja = loja;
        this.carrinho = carrinho;
        this.janela = janela;
    }

    public void iniciar() {
        janela.configurarCatalogo(loja.catalogo().produtos());
        janela.configurarFretes(freteNormal.calcularTotal(BigDecimal.ZERO), freteExpresso.calcularTotal(BigDecimal.ZERO));
        loja.cadastrarObservador(janela.notificacaoPara("Cliente"));
        loja.cadastrarObservador(janela.notificacaoPara("Administrador"));

        janela.aoCadastrar(() -> janela.abrirCadastro(dados -> salvarProduto(null, dados)));
        janela.aoConsultar(() -> janela.abrirConsulta(loja.catalogo().produtos()));
        janela.aoEditar(this::editarProduto);
        janela.aoExcluir(this::excluirProduto);
        janela.aoAlterarSelecao(this::atualizarCompra);
        janela.aoAdicionar(this::adicionarAoCarrinho);
        janela.aoRemover(this::removerDoCarrinho);
        janela.aoRealizarPedido(this::finalizarCompra);
        janela.aoAvancarStatus(this::avancarStatus);
        janela.atualizarCarrinho(carrinho.itens(), null);
        atualizarCompra();
        janela.exibir();
    }

    private void editarProduto() {
        Produto produto = janela.produtoSelecionado();
        janela.abrirEdicao(produto, dados -> salvarProduto(produto, dados));
    }

    private void excluirProduto() {
        Produto produto = janela.produtoSelecionado();
        janela.abrirExclusao(produto, carrinho.quantidade(produto), () -> {
            loja.catalogo().excluir(produto);
            carrinho.removerProduto(produto);
            janela.atualizarCarrinho(carrinho.itens(), janela.itemSelecionado());
            janela.removerProdutoDoCatalogo(produto);
            atualizarCompra();
        });
    }

    private void salvarProduto(Produto selecionado, JanelaLoja.DadosProduto dados) {
        BigDecimal preco;
        int estoque;
        try {
            preco = new BigDecimal(dados.preco().strip().replace(',', '.'));
            estoque = Integer.parseInt(dados.estoque().strip());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Informe um preço válido e uma quantidade inteira.", erro);
        }

        if (selecionado == null) {
            Produto produto = loja.catalogo().cadastrar(dados.nome(), preco, estoque);
            janela.mostrarProdutoCadastrado(produto);
        } else {
            loja.catalogo().atualizar(selecionado, dados.nome(), preco, estoque);
        }
        atualizarCompra();
    }

    private void adicionarAoCarrinho() {
        Produto produto = janela.produtoSelecionado();
        if (carrinho.adicionar(produto)) {
            janela.atualizarCarrinho(carrinho.itens(), produto);
            atualizarCompra();
        }
    }

    private void removerDoCarrinho() {
        Produto produto = janela.itemSelecionado();
        carrinho.removerUnidade(produto);
        janela.atualizarCarrinho(carrinho.itens(), produto);
        atualizarCompra();
    }

    private void finalizarCompra() {
        try {
            Pedido pedido = loja.realizarPedido(carrinho, freteSelecionado());
            carrinho.limpar();
            janela.atualizarCarrinho(carrinho.itens(), null);
            janela.atualizarStatus(pedido, loja.proximoPedido());
        } catch (IllegalStateException erro) {
            janela.mostrarEstoqueInsuficiente(erro.getMessage());
        }
        atualizarCompra();
    }

    private void avancarStatus() {
        Pedido pedido = loja.proximoPedido();
        if (pedido != null) {
            loja.avancarStatus();
            janela.atualizarStatus(pedido, loja.proximoPedido());
        }
    }

    private void atualizarCompra() {
        BigDecimal subtotal = carrinho.subtotal();
        BigDecimal total = carrinho.estaVazio() ? null : freteSelecionado().calcularTotal(subtotal);
        janela.atualizarCompra(carrinho.podeAdicionar(janela.produtoSelecionado()), subtotal, total);
    }

    private Frete freteSelecionado() {
        return janela.freteExpressoSelecionado() ? freteExpresso : freteNormal;
    }
}
