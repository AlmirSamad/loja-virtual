package loja.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import loja.Carrinho;
import loja.Frete;
import loja.FreteExpresso;
import loja.FreteNormal;
import loja.Loja;
import loja.Pedido;
import loja.Produto;

public final class JanelaLoja {
    private final Loja loja = new Loja();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final JComboBox<Produto> catalogo = new JComboBox<>(loja.catalogo().produtos().toArray(Produto[]::new));
    private final JLabel detalhesProduto = new JLabel();
    private final Carrinho carrinho = new Carrinho();
    private final DefaultListModel<Produto> itensCarrinho = new DefaultListModel<>();
    private final JList<Produto> listaCarrinho = new JList<>(itensCarrinho);
    private final JButton adicionar = new JButton("Adicionar ao carrinho");
    private final JButton remover = new JButton("Remover unidade");
    private final JLabel subtotal = new JLabel();
    private final Frete freteNormal = new FreteNormal();
    private final Frete freteExpresso = new FreteExpresso();
    private final JComboBox<String> fretes = new JComboBox<>(new String[]{
        "Normal — " + valorFrete(freteNormal),
        "Expresso — " + valorFrete(freteExpresso),
    });
    private final JLabel total = new JLabel();
    private final JButton realizar = new JButton("Realizar pedido");
    private final JLabel status = new JLabel("Nenhum pedido realizado");
    private final JButton avancar = new JButton("Avançar status");
    private final JTextArea notificacoes = new JTextArea(12, 44);

    public void exibir() {
        JFrame janela = new JFrame("Loja Virtual");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton cadastrar = new JButton("Cadastrar produto");
        JButton editar = new JButton("Editar produto");
        JPanel acoesProduto = new JPanel(new GridLayout(1, 2, 6, 0));
        acoesProduto.add(cadastrar);
        acoesProduto.add(editar);
        JPanel compra = new JPanel(new GridLayout(0, 1, 0, 6));
        compra.add(acoesProduto);
        JLabel rotuloProduto = new JLabel("Produto");
        rotuloProduto.setLabelFor(catalogo);
        compra.add(rotuloProduto);
        compra.add(catalogo);
        compra.add(detalhesProduto);
        compra.add(adicionar);
        JPanel painelPedido = new JPanel(new GridLayout(0, 1, 0, 6));
        JLabel rotuloFrete = new JLabel("Modalidade de frete");
        rotuloFrete.setLabelFor(fretes);
        painelPedido.add(rotuloFrete);
        painelPedido.add(fretes);
        painelPedido.add(subtotal);
        painelPedido.add(total);
        painelPedido.add(realizar);
        painelPedido.add(status);
        painelPedido.add(avancar);
        conteudo.add(compra, BorderLayout.NORTH);

        listaCarrinho.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCarrinho.setVisibleRowCount(4);
        DefaultListCellRenderer renderizador = new DefaultListCellRenderer();
        listaCarrinho.setCellRenderer((lista, produto, indice, selecionado, foco) -> {
            int quantidade = carrinho.quantidade(produto);
            String item = quantidade + " × " + produto.nome() + " — " + moeda.format(produto.preco()) + " por unidade";
            if (quantidade > produto.estoque()) {
                item += " (disponíveis: " + produto.estoque() + ")";
            }
            return renderizador.getListCellRendererComponent(lista, item, indice, selecionado, foco);
        });
        JPanel painelCarrinho = new JPanel(new BorderLayout(0, 6));
        painelCarrinho.setBorder(BorderFactory.createTitledBorder("Carrinho"));
        painelCarrinho.add(new JScrollPane(listaCarrinho), BorderLayout.CENTER);
        painelCarrinho.add(remover, BorderLayout.SOUTH);

        notificacoes.setEditable(false);
        notificacoes.setLineWrap(true);
        notificacoes.setWrapStyleWord(true);
        JScrollPane rolagem = new JScrollPane(notificacoes);
        rolagem.setBorder(BorderFactory.createTitledBorder("Histórico de notificações"));
        JPanel acompanhamento = new JPanel(new BorderLayout(0, 6));
        acompanhamento.add(painelPedido, BorderLayout.NORTH);
        acompanhamento.add(rolagem, BorderLayout.CENTER);
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.add(painelCarrinho, BorderLayout.NORTH);
        centro.add(acompanhamento, BorderLayout.CENTER);
        conteudo.add(centro, BorderLayout.CENTER);

        loja.cadastrarObservador(new NotificacaoPedido("Cliente", moeda, this::registrar));
        loja.cadastrarObservador(new NotificacaoPedido("Administrador", moeda, this::registrar));
        cadastrar.addActionListener(evento -> abrirFormularioProduto(janela, null));
        editar.addActionListener(evento -> abrirFormularioProduto(janela, produtoSelecionado()));
        catalogo.addActionListener(evento -> atualizarCompra());
        fretes.addActionListener(evento -> atualizarCompra());
        adicionar.addActionListener(evento -> adicionarAoCarrinho());
        listaCarrinho.addListSelectionListener(evento -> remover.setEnabled(!listaCarrinho.isSelectionEmpty()));
        remover.addActionListener(evento -> {
            Produto produto = listaCarrinho.getSelectedValue();
            carrinho.removerUnidade(produto);
            if (carrinho.quantidade(produto) == 0) {
                itensCarrinho.removeElement(produto);
            }
            atualizarCompra();
        });
        realizar.addActionListener(evento -> finalizarCompra(janela));
        avancar.addActionListener(evento -> {
            Pedido pedido = loja.proximoPedido();
            loja.avancarStatus();
            atualizarStatus(pedido);
        });
        atualizarCompra();
        remover.setEnabled(false);
        avancar.setEnabled(false);

        janela.setContentPane(conteudo);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    private Frete freteSelecionado() {
        return fretes.getSelectedIndex() == 0 ? freteNormal : freteExpresso;
    }

    private String valorFrete(Frete frete) {
        return moeda.format(frete.calcularTotal(BigDecimal.ZERO));
    }

    private void abrirFormularioProduto(JFrame janela, Produto selecionado) {
        JTextField nome = new JTextField(22);
        JTextField preco = new JTextField(22);
        JTextField estoque = new JTextField("0", 22);
        String titulo = "Cadastrar produto";
        if (selecionado != null) {
            titulo = "Editar produto";
            nome.setText(selecionado.nome());
            preco.setText(selecionado.preco().toPlainString().replace('.', ','));
            estoque.setText(Integer.toString(selecionado.estoque()));
        }
        Object[] campos = {"Nome", nome, "Preço em reais (ex.: 99,90)", preco, "Quantidade em estoque", estoque};

        while (JOptionPane.showConfirmDialog(janela, campos, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                BigDecimal valor = new BigDecimal(preco.getText().strip().replace(',', '.'));
                int quantidade = Integer.parseInt(estoque.getText().strip());
                if (selecionado == null) {
                    Produto produto = loja.catalogo().cadastrar(nome.getText(), valor, quantidade);
                    catalogo.addItem(produto);
                    catalogo.setSelectedItem(produto);
                } else {
                    loja.catalogo().atualizar(selecionado, nome.getText(), valor, quantidade);
                    catalogo.repaint();
                }
            } catch (NumberFormatException erro) {
                JOptionPane.showMessageDialog(janela, "Informe um preço válido e uma quantidade inteira.",
                    "Dados inválidos", JOptionPane.ERROR_MESSAGE);
                continue;
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(janela, erro.getMessage(), "Dados inválidos", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            atualizarCompra();
            return;
        }
    }

    private Produto produtoSelecionado() {
        return (Produto) catalogo.getSelectedItem();
    }

    private void adicionarAoCarrinho() {
        Produto produto = produtoSelecionado();
        if (!carrinho.adicionar(produto)) {
            return;
        }
        if (carrinho.quantidade(produto) == 1) {
            itensCarrinho.addElement(produto);
        }
        listaCarrinho.setSelectedValue(produto, true);
        atualizarCompra();
    }

    private void finalizarCompra(JFrame janela) {
        try {
            Pedido pedido = loja.realizarPedido(carrinho, freteSelecionado());
            carrinho.limpar();
            itensCarrinho.clear();
            atualizarStatus(pedido);
        } catch (IllegalStateException erro) {
            JOptionPane.showMessageDialog(janela, erro.getMessage(), "Estoque insuficiente", JOptionPane.WARNING_MESSAGE);
        }
        atualizarCompra();
    }

    private void atualizarCompra() {
        Produto produto = produtoSelecionado();
        if (produto == null) {
            detalhesProduto.setText("Nenhum produto selecionado");
        } else {
            String disponibilidade = produto.estoque() == 0 ? "Sem estoque" : "Em estoque: " + produto.estoque();
            detalhesProduto.setText(moeda.format(produto.preco()) + " — " + disponibilidade);
        }
        adicionar.setEnabled(carrinho.podeAdicionar(produto));
        BigDecimal valorItens = carrinho.subtotal();
        subtotal.setText("Subtotal: " + moeda.format(valorItens));
        total.setText("Total com frete: " + (carrinho.estaVazio() ? "—" : moeda.format(freteSelecionado().calcularTotal(valorItens))));
        realizar.setEnabled(!carrinho.estaVazio());
        listaCarrinho.repaint();
    }

    private void atualizarStatus(Pedido pedido) {
        status.setText("Pedido #" + pedido.numero() + " — " + pedido.status());
        Pedido proximo = loja.proximoPedido();
        avancar.setEnabled(proximo != null);
        avancar.setText(proximo == null ? "Avançar status" : "Avançar status do pedido #" + proximo.numero());
    }

    private void registrar(String mensagem) {
        notificacoes.append(mensagem + "\n");
        notificacoes.setCaretPosition(notificacoes.getDocument().getLength());
    }
}
