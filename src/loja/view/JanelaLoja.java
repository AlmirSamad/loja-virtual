package loja.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import loja.model.ObservadorPedido;
import loja.model.Pedido;
import loja.model.Produto;

public final class JanelaLoja {
    public record DadosProduto(String nome, String preco, String estoque) {}

    private static final Color FUNDO = new Color(0xEDF2F7);
    private static final Color SUPERFICIE = Color.WHITE;
    private static final Color TEXTO = new Color(0x152638);
    private static final Color TEXTO_SECUNDARIO = new Color(0x4F6072);
    private static final Color BORDA = new Color(0xD7E1EB);
    private static final Color DESTAQUE = new Color(0x075C55);
    private static final Color DESTAQUE_CLARO = new Color(0xE4F3F0);
    private static final Color CAMPO = new Color(0xF5F8FB);
    private static final Font FONTE = new Font(Font.SANS_SERIF, Font.PLAIN, 14);

    private final JFrame janela = new JFrame("Loja Virtual");
    private final JButton cadastrar = new JButton("Cadastrar produto");
    private final JButton consultar = new JButton("Consultar catálogo");
    private final JButton editar = new JButton("Editar produto");
    private final JButton excluir = new JButton("Excluir produto");
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final JComboBox<Produto> catalogo = new JComboBox<>();
    private final JLabel detalhesProduto = new JLabel();
    private Map<Produto, Integer> quantidades = Map.of();
    private final DefaultListModel<Produto> itensCarrinho = new DefaultListModel<>();
    private final JList<Produto> listaCarrinho = new JList<>(itensCarrinho);
    private final JButton adicionar = new JButton("Adicionar ao carrinho");
    private final JButton remover = new JButton("Remover unidade");
    private final JLabel subtotal = new JLabel();
    private final JComboBox<String> fretes = new JComboBox<>();
    private final JLabel total = new JLabel();
    private final JButton realizar = new JButton("Realizar pedido");
    private final JLabel status = new JLabel("Nenhum pedido realizado");
    private final JButton avancar = new JButton("Avançar status");
    private final JTextArea notificacoes = new JTextArea(6, 24);

    public JanelaLoja() {
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel conteudo = new JPanel(new BorderLayout(0, 18));
        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

        JLabel titulo = rotulo("Loja Virtual", 28, Font.BOLD, Color.WHITE);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(TEXTO);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cabecalho.add(titulo);
        conteudo.add(cabecalho, BorderLayout.NORTH);

        estilizarBotao(cadastrar, false);
        estilizarBotao(consultar, false);
        estilizarBotao(editar, false);
        estilizarBotao(excluir, false);
        estilizarBotao(adicionar, true);
        estilizarBotao(remover, false);
        estilizarBotao(realizar, true);
        estilizarBotao(avancar, false);
        estilizarSeletor(catalogo);
        estilizarSeletor(fretes);

        JPanel acoesProduto = new JPanel(new GridLayout(2, 2, 8, 8));
        acoesProduto.setOpaque(false);
        acoesProduto.add(cadastrar);
        acoesProduto.add(consultar);
        acoesProduto.add(editar);
        acoesProduto.add(excluir);
        JPanel catalogoPainel = secao("Catálogo");
        JPanel compra = new JPanel(new GridLayout(0, 1, 0, 8));
        compra.setOpaque(false);
        JLabel rotuloProduto = rotulo("Produto", 14, Font.BOLD, TEXTO);
        rotuloProduto.setLabelFor(catalogo);
        compra.add(rotuloProduto);
        compra.add(catalogo);
        detalhesProduto.setFont(FONTE);
        detalhesProduto.setForeground(TEXTO_SECUNDARIO);
        compra.add(detalhesProduto);
        compra.add(adicionar);
        catalogoPainel.add(compra, BorderLayout.CENTER);
        catalogoPainel.add(acoesProduto, BorderLayout.SOUTH);

        JPanel resumo = secao("Resumo da compra");
        JPanel painelPedido = new JPanel(new GridLayout(0, 1, 0, 8));
        painelPedido.setOpaque(false);
        JLabel rotuloFrete = rotulo("Modalidade de frete", 14, Font.BOLD, TEXTO);
        rotuloFrete.setLabelFor(fretes);
        painelPedido.add(rotuloFrete);
        painelPedido.add(fretes);
        subtotal.setFont(FONTE);
        subtotal.setForeground(TEXTO_SECUNDARIO);
        painelPedido.add(subtotal);
        total.setFont(FONTE.deriveFont(Font.BOLD, 18f));
        total.setForeground(DESTAQUE);
        total.setBackground(DESTAQUE_CLARO);
        total.setOpaque(true);
        total.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        painelPedido.add(total);
        painelPedido.add(realizar);
        resumo.add(painelPedido, BorderLayout.CENTER);

        listaCarrinho.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCarrinho.setVisibleRowCount(5);
        listaCarrinho.setFixedCellHeight(34);
        listaCarrinho.setFont(FONTE);
        listaCarrinho.setForeground(TEXTO);
        listaCarrinho.setBackground(CAMPO);
        listaCarrinho.setSelectionBackground(DESTAQUE_CLARO);
        listaCarrinho.setSelectionForeground(DESTAQUE);
        DefaultListCellRenderer renderizador = new DefaultListCellRenderer();
        listaCarrinho.setCellRenderer((lista, produto, indice, selecionado, foco) -> {
            int quantidade = quantidades.get(produto);
            String item = quantidade + " × " + produto.nome() + " — " + moeda.format(produto.preco()) + " por unidade";
            if (quantidade > produto.estoque()) {
                item += " (disponíveis: " + produto.estoque() + ")";
            }
            JLabel linha = (JLabel) renderizador.getListCellRendererComponent(lista, item, indice, selecionado, foco);
            linha.setBorder(BorderFactory.createCompoundBorder(linha.getBorder(),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return linha;
        });
        JPanel painelCarrinho = secao("Carrinho");
        JScrollPane rolagemCarrinho = new JScrollPane(listaCarrinho);
        rolagemCarrinho.setBorder(BorderFactory.createLineBorder(BORDA));
        JPanel itens = new JPanel(new BorderLayout(0, 10));
        itens.setOpaque(false);
        itens.add(rolagemCarrinho, BorderLayout.CENTER);
        itens.add(remover, BorderLayout.SOUTH);
        painelCarrinho.add(itens, BorderLayout.CENTER);

        notificacoes.setEditable(false);
        notificacoes.setLineWrap(true);
        notificacoes.setWrapStyleWord(true);
        notificacoes.setFont(FONTE.deriveFont(13f));
        notificacoes.setForeground(TEXTO);
        notificacoes.setBackground(CAMPO);
        notificacoes.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane rolagem = new JScrollPane(notificacoes);
        rolagem.setBorder(BorderFactory.createLineBorder(BORDA));
        JPanel acompanhamento = secao("Acompanhamento do pedido");
        JPanel historico = new JPanel(new BorderLayout(0, 6));
        historico.setOpaque(false);
        JLabel tituloHistorico = rotulo("Histórico de notificações", 13, Font.BOLD, TEXTO_SECUNDARIO);
        tituloHistorico.setLabelFor(notificacoes);
        historico.add(tituloHistorico, BorderLayout.NORTH);
        historico.add(rolagem, BorderLayout.CENTER);
        JPanel pedido = new JPanel(new BorderLayout(0, 10));
        pedido.setOpaque(false);
        status.setFont(FONTE.deriveFont(Font.BOLD));
        status.setForeground(DESTAQUE);
        pedido.add(status, BorderLayout.NORTH);
        pedido.add(historico, BorderLayout.CENTER);
        pedido.add(avancar, BorderLayout.SOUTH);
        acompanhamento.add(pedido, BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 16, 0));
        centro.setOpaque(false);
        centro.add(coluna(catalogoPainel, painelCarrinho));
        centro.add(coluna(resumo, acompanhamento));
        conteudo.add(centro, BorderLayout.CENTER);

        listaCarrinho.addListSelectionListener(evento -> remover.setEnabled(!listaCarrinho.isSelectionEmpty()));
        remover.setEnabled(false);
        avancar.setEnabled(false);
        janela.setContentPane(conteudo);
    }

    public void exibir() {
        janela.pack();
        janela.setMinimumSize(janela.getSize());
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    private static JLabel rotulo(String texto, int tamanho, int estilo, Color cor) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(FONTE.deriveFont(estilo, (float) tamanho));
        rotulo.setForeground(cor);
        return rotulo;
    }

    private static JPanel secao(String titulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(SUPERFICIE);
        painel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDA),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        painel.add(rotulo(titulo, 18, Font.BOLD, TEXTO), BorderLayout.NORTH);
        return painel;
    }

    private static JPanel coluna(JPanel superior, JPanel inferior) {
        JPanel coluna = new JPanel(new BorderLayout(0, 14));
        coluna.setOpaque(false);
        coluna.add(superior, BorderLayout.NORTH);
        coluna.add(inferior, BorderLayout.CENTER);
        return coluna;
    }

    private static void estilizarSeletor(JComboBox<?> seletor) {
        seletor.setFont(FONTE);
        seletor.setForeground(TEXTO);
        seletor.setBackground(CAMPO);
        seletor.setPreferredSize(new Dimension(300, 34));
    }

    private static void estilizarBotao(JButton botao, boolean principal) {
        botao.setUI(new BasicButtonUI());
        botao.setFont(FONTE.deriveFont(Font.BOLD));
        botao.setOpaque(true);
        Border espaco = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        Runnable atualizarCores = () -> {
            boolean ativo = botao.isEnabled();
            boolean pressionado = botao.getModel().isPressed() && botao.getModel().isArmed();
            boolean realce = botao.getModel().isRollover() || pressionado;
            Color base = principal && ativo ? DESTAQUE : CAMPO;
            botao.setBackground(realce && ativo ? base.darker() : base);
            botao.setForeground(principal && ativo ? Color.WHITE : TEXTO);
            Color contorno = botao.hasFocus() ? TEXTO : principal && ativo ? DESTAQUE : BORDA;
            botao.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(contorno, 2), espaco));
        };
        botao.setRolloverEnabled(true);
        botao.getModel().addChangeListener(evento -> atualizarCores.run());
        botao.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evento) {
                atualizarCores.run();
            }

            @Override
            public void focusLost(FocusEvent evento) {
                atualizarCores.run();
            }
        });
        atualizarCores.run();
    }

    public void configurarCatalogo(List<Produto> produtos) {
        produtos.forEach(catalogo::addItem);
    }

    public void configurarFretes(BigDecimal taxaNormal, BigDecimal taxaExpressa) {
        fretes.addItem("Normal — " + moeda.format(taxaNormal));
        fretes.addItem("Expresso — " + moeda.format(taxaExpressa));
    }

    public void aoCadastrar(Runnable acao) {
        cadastrar.addActionListener(evento -> acao.run());
    }

    public void aoConsultar(Runnable acao) {
        consultar.addActionListener(evento -> acao.run());
    }

    public void aoEditar(Runnable acao) {
        editar.addActionListener(evento -> acao.run());
    }

    public void aoExcluir(Runnable acao) {
        excluir.addActionListener(evento -> acao.run());
    }

    public void aoAlterarSelecao(Runnable acao) {
        catalogo.addActionListener(evento -> acao.run());
        fretes.addActionListener(evento -> acao.run());
    }

    public void aoAdicionar(Runnable acao) {
        adicionar.addActionListener(evento -> acao.run());
    }

    public void aoRemover(Runnable acao) {
        remover.addActionListener(evento -> acao.run());
    }

    public void aoRealizarPedido(Runnable acao) {
        realizar.addActionListener(evento -> acao.run());
    }

    public void aoAvancarStatus(Runnable acao) {
        avancar.addActionListener(evento -> acao.run());
    }

    public boolean freteExpressoSelecionado() {
        return fretes.getSelectedIndex() == 1;
    }

    public Produto itemSelecionado() {
        return listaCarrinho.getSelectedValue();
    }

    public void mostrarProdutoCadastrado(Produto produto) {
        catalogo.addItem(produto);
        catalogo.setSelectedItem(produto);
    }

    public void removerProdutoDoCatalogo(Produto produto) {
        catalogo.removeItem(produto);
    }

    public void atualizarCarrinho(Map<Produto, Integer> itens, Produto selecionado) {
        quantidades = Map.copyOf(itens);
        itensCarrinho.clear();
        itens.keySet().forEach(itensCarrinho::addElement);
        listaCarrinho.setSelectedValue(selecionado, true);
    }

    public ObservadorPedido notificacaoPara(String destinatario) {
        return new NotificacaoPedido(destinatario, moeda, this::registrar);
    }

    public void abrirCadastro(Consumer<DadosProduto> salvar) {
        abrirFormularioProduto("Cadastrar produto", null, salvar);
    }

    public void abrirEdicao(Produto produto, Consumer<DadosProduto> salvar) {
        abrirFormularioProduto("Editar produto", produto, salvar);
    }

    private void abrirFormularioProduto(String titulo, Produto selecionado, Consumer<DadosProduto> salvar) {
        JDialog dialogo = new JDialog(janela, titulo, true);
        JTextField nome = new JTextField(22);
        JTextField preco = new JTextField(22);
        JTextField estoque = new JTextField("0", 22);
        if (selecionado != null) {
            nome.setText(selecionado.nome());
            preco.setText(selecionado.preco().toPlainString().replace('.', ','));
            estoque.setText(Integer.toString(selecionado.estoque()));
        }
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 6));
        campos.setOpaque(false);
        adicionarCampo(campos, "Nome", nome);
        adicionarCampo(campos, "Preço em reais (ex.: 99,90)", preco);
        adicionarCampo(campos, "Quantidade em estoque", estoque);

        JButton confirmar = new JButton(selecionado == null ? "Cadastrar" : "Salvar alterações");
        confirmar.addActionListener(evento -> {
            try {
                salvar.accept(new DadosProduto(nome.getText(), preco.getText(), estoque.getText()));
                dialogo.dispose();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(dialogo, erro.getMessage(), "Dados inválidos", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialogo.getRootPane().setDefaultButton(confirmar);
        exibirDialogo(dialogo, campos, "Cancelar", confirmar);
    }

    public void abrirConsulta(List<Produto> produtos) {
        JDialog dialogo = new JDialog(janela, "Consultar catálogo", true);
        DefaultTableModel dados = new DefaultTableModel(new String[]{"Produto", "Preço", "Estoque"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        for (Produto produto : produtos) {
            dados.addRow(new Object[]{produto.nome(), moeda.format(produto.preco()), produto.estoque()});
        }

        JTable tabela = new JTable(dados);
        tabela.setFont(FONTE);
        tabela.setRowHeight(30);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabela.getTableHeader().setFont(FONTE.deriveFont(Font.BOLD));
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setPreferredScrollableViewportSize(new Dimension(420, 180));
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(BORDA));
        JPanel consulta = new JPanel(new BorderLayout(0, 8));
        consulta.setOpaque(false);
        if (produtos.isEmpty()) {
            consulta.add(rotulo("Nenhum produto cadastrado.", 14, Font.PLAIN, TEXTO_SECUNDARIO), BorderLayout.NORTH);
        }
        consulta.add(rolagem, BorderLayout.CENTER);
        exibirDialogo(dialogo, consulta, "Fechar", null);
    }

    public void abrirExclusao(Produto produto, int unidadesNoCarrinho, Runnable excluirProduto) {
        JDialog dialogo = new JDialog(janela, "Excluir produto", true);
        JPanel detalhes = new JPanel(new GridLayout(0, 1, 0, 6));
        detalhes.setOpaque(false);
        detalhes.add(rotulo("Confirma a exclusão do produto selecionado?", 14, Font.PLAIN, TEXTO));
        detalhes.add(rotulo(produto.nome(), 16, Font.BOLD, TEXTO));
        if (unidadesNoCarrinho > 0) {
            detalhes.add(rotulo("O produto também será removido do carrinho.", 14, Font.PLAIN, TEXTO_SECUNDARIO));
        }
        JButton confirmar = new JButton("Excluir produto");
        confirmar.addActionListener(evento -> {
            excluirProduto.run();
            dialogo.dispose();
        });
        exibirDialogo(dialogo, detalhes, "Cancelar", confirmar);
    }

    private void exibirDialogo(JDialog dialogo, JPanel detalhes, String textoFechar, JButton confirmar) {
        JButton fechar = new JButton(textoFechar);
        estilizarBotao(fechar, false);
        fechar.addActionListener(evento -> dialogo.dispose());
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(fechar);
        if (confirmar != null) {
            estilizarBotao(confirmar, true);
            acoes.add(confirmar);
        }
        JPanel conteudo = secao(dialogo.getTitle());
        conteudo.add(detalhes, BorderLayout.CENTER);
        conteudo.add(acoes, BorderLayout.SOUTH);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setContentPane(conteudo);
        dialogo.pack();
        dialogo.setMinimumSize(dialogo.getSize());
        dialogo.setLocationRelativeTo(janela);
        dialogo.setVisible(true);
    }

    private static void adicionarCampo(JPanel formulario, String texto, JTextField campo) {
        JLabel rotulo = rotulo(texto, 14, Font.BOLD, TEXTO);
        rotulo.setLabelFor(campo);
        campo.setFont(FONTE);
        campo.setForeground(TEXTO);
        campo.setBackground(CAMPO);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDA),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        formulario.add(rotulo);
        formulario.add(campo);
    }

    public Produto produtoSelecionado() {
        return (Produto) catalogo.getSelectedItem();
    }

    public void mostrarEstoqueInsuficiente(String mensagem) {
        JOptionPane.showMessageDialog(janela, mensagem, "Estoque insuficiente", JOptionPane.WARNING_MESSAGE);
    }

    public void atualizarCompra(boolean podeAdicionar, BigDecimal valorItens, BigDecimal valorTotal) {
        Produto produto = produtoSelecionado();
        editar.setEnabled(produto != null);
        excluir.setEnabled(produto != null);
        if (produto == null) {
            detalhesProduto.setText("Nenhum produto selecionado");
        } else {
            String disponibilidade = produto.estoque() == 0 ? "Sem estoque" : "Em estoque: " + produto.estoque();
            detalhesProduto.setText(moeda.format(produto.preco()) + " — " + disponibilidade);
        }
        adicionar.setEnabled(podeAdicionar);
        subtotal.setText("Subtotal: " + moeda.format(valorItens));
        total.setText("Total com frete: " + (valorTotal == null ? "—" : moeda.format(valorTotal)));
        realizar.setEnabled(valorTotal != null);
        catalogo.repaint();
        listaCarrinho.repaint();
    }

    public void atualizarStatus(Pedido pedido, Pedido proximo) {
        status.setText("Pedido #" + pedido.numero() + " — " + pedido.status());
        avancar.setEnabled(proximo != null);
        avancar.setText(proximo == null ? "Avançar status" : "Avançar status do pedido #" + proximo.numero());
    }

    private void registrar(String mensagem) {
        notificacoes.append(mensagem + "\n");
        notificacoes.setCaretPosition(notificacoes.getDocument().getLength());
    }
}
