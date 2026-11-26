# Loja Virtual

Aplicação desktop em Java que simula compras e o acompanhamento de pedidos. O projeto demonstra os padrões comportamentais Strategy e Observer e o uso de coleções Java em uma interface Swing. A especificação original está em [src/AGENTS.md](src/AGENTS.md).

## Como executar

Abra a pasta do projeto no IntelliJ IDEA, configure um JDK e execute o método `main` de [src/Main.java](src/Main.java). O projeto foi desenvolvido com JDK 25 e usa apenas a biblioteca padrão do Java.

No PowerShell, a partir da raiz do projeto, também é possível compilar e executar com:

```powershell
$fontes = Get-ChildItem -Path src -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $fontes
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

## Funcionalidades

1. **Consultar o catálogo.** A loja inicia com um computador de R$ 3.500,00 e uma unidade em estoque. Ao selecionar um produto, a janela mostra seu preço e a quantidade disponível.
2. **Cadastrar e editar produtos.** Use **Cadastrar produto** para informar nome, preço e estoque inicial. Selecione um produto e use **Editar produto** para modificar esses dados. O nome precisa estar preenchido, o preço deve ser positivo e ter até duas casas decimais, e o estoque deve ser um inteiro maior ou igual a zero. Produtos esgotados permanecem visíveis como **Sem estoque**.
3. **Montar o carrinho.** Selecione um produto e clique em **Adicionar ao carrinho** uma vez por unidade. O carrinho aceita produtos diferentes e várias unidades do mesmo produto, até o limite disponível. Para reduzir a quantidade, selecione o item e clique em **Remover unidade**. A última remoção retira o item da lista.
4. **Escolher o frete e conferir o total.** O subtotal soma o preço unitário multiplicado pela quantidade de cada item. O frete normal acrescenta R$ 30,00 e o expresso acrescenta R$ 60,00, uma vez por pedido. Uma unidade do computador sai por R$ 3.530,00 no frete normal ou R$ 3.560,00 no expresso.
5. **Realizar o pedido.** A loja verifica o estoque de todos os itens ao clicar em **Realizar pedido**. Se uma edição tiver reduzido o estoque abaixo da quantidade solicitada, a compra é bloqueada, o carrinho permanece disponível para ajuste e nenhuma unidade é baixada. Quando a compra é concluída, a loja baixa as quantidades, cria um pedido, coloca-o no fim da fila e esvazia o carrinho da janela.
6. **Acompanhar o pedido.** O botão **Avançar status** identifica o próximo pedido da fila e o move pela sequência **Recebido → Em processamento → Enviado → Entregue**. Na entrega, o pedido sai da fila. O histórico de notificações registra a criação e cada mudança para **Cliente** e **Administrador**, com número do pedido, itens, status e valor total.

O catálogo, o carrinho e os pedidos ficam em memória durante a execução. As notificações são exibidas na janela da simulação.

## Padrões comportamentais

| Padrão | Implementação |
| --- | --- |
| **Strategy** | A interface `Frete` define o cálculo do total. `FreteNormal` e `FreteExpresso` aplicam suas respectivas tarifas. A janela seleciona a estratégia e `Loja` a usa ao finalizar o pedido. |
| **Observer** | `Loja` mantém os objetos inscritos como `ObservadorPedido` e chama `statusAlterado` na criação e em cada avanço de status. A janela registra duas instâncias de `NotificacaoPedido`, uma para cada destinatário. |

## Estruturas de dados

| Estrutura | Uso |
| --- | --- |
| `List` e `ArrayList` | Guardam os produtos do catálogo e os observadores. Cada pedido também guarda uma lista imutável dos itens comprados. |
| `Map` e `LinkedHashMap` | Associam cada produto à quantidade no carrinho e preservam a ordem de inclusão. |
| `Queue` e `ArrayDeque` | Organizam os pedidos em ordem de chegada. O primeiro permanece na fila até ser entregue. |
| `Stack` | Guarda a sequência de status de cada pedido. O topo indica o status atual. |
| `Iterator` | Percorre os observadores durante a notificação e permite consultar os status de um pedido em ordem cronológica. |

## Referência de classes e métodos

O código de domínio está em [src/loja](src/loja). A interface Swing e o adaptador de notificações estão em [src/loja/ui](src/loja/ui).

### Main

| Método | Função |
| --- | --- |
| `main(args)` | Agenda a criação e a exibição da janela na thread de eventos do Swing. |

### Loja

| Método | Função |
| --- | --- |
| `Loja()` | Inicializa a loja e cadastra o computador de demonstração. |
| `catalogo()` | Retorna o catálogo associado à loja. |
| `cadastrarObservador(observador)` | Inscreve um observador para receber os eventos dos pedidos. |
| `realizarPedido(carrinho, frete)` | Rejeita carrinho vazio, confere o cadastro e o estoque dos produtos, calcula o total, baixa as unidades, cria o pedido, insere-o na fila e avisa os observadores. |
| `proximoPedido()` | Consulta o primeiro pedido pendente sem retirá-lo da fila. Retorna `null` quando a fila está vazia. |
| `avancarStatus()` | Avança o primeiro pedido, remove-o da fila após a entrega e notifica os observadores. Com a fila vazia, encerra sem alteração. |
| `notificar(pedido)` | Percorre uma cópia da lista de observadores e chama `statusAlterado` em cada um. |

### Catalogo e Produto

| Classe e método | Função |
| --- | --- |
| `Catalogo.cadastrar(nome, preco, estoque)` | Cria, armazena e retorna um produto com os dados informados. |
| `Catalogo.produtos()` | Retorna uma cópia da lista de produtos para consulta. |
| `Catalogo.atualizar(produto, nome, preco, estoque)` | Confere se o produto pertence à loja e aplica os novos dados. |
| `Catalogo.verificarCadastro(produto)` | Lança `IllegalArgumentException` se o produto estiver fora do catálogo. |
| `Produto(nome, preco, estoque)` | Inicializa o produto usando as mesmas regras de validação da edição. |
| `Produto.atualizar(nome, preco, estoque)` | Valida os três campos antes de gravá-los e armazena o preço com duas casas decimais. |
| `Produto.nome()`, `preco()` e `estoque()` | Retornam os dados atuais do produto. |
| `Produto.baixarEstoque(quantidade)` | Subtrai as unidades. Lança `IllegalStateException` quando a quantidade é inválida ou excede o estoque. |
| `Produto.toString()` | Retorna o nome usado para identificar o produto no seletor da janela. |

### Carrinho

| Método | Função |
| --- | --- |
| `quantidade(produto)` | Retorna a quantidade do produto no carrinho ou zero se ele estiver ausente. |
| `podeAdicionar(produto)` | Verifica se há um produto selecionado e se ainda cabe uma unidade dentro do estoque disponível. |
| `adicionar(produto)` | Acrescenta uma unidade se houver disponibilidade e retorna se a inclusão ocorreu. |
| `removerUnidade(produto)` | Diminui a quantidade em uma unidade e remove a entrada quando ela chega a zero. |
| `estaVazio()` | Indica se o carrinho está sem itens. |
| `limpar()` | Remove todos os itens após a finalização na interface. |
| `subtotal()` | Soma o preço atual de cada produto multiplicado pela quantidade. |
| `itens()` | Expõe à loja uma visão somente para leitura das quantidades, usada no fechamento do pedido. |

### Pedido, ItemPedido e StatusPedido

| Classe e método | Função |
| --- | --- |
| `Pedido(numero, itens, total)` | Guarda número, itens e total e registra o estado inicial **Recebido**. |
| `Pedido.numero()`, `itens()` e `total()` | Retornam os dados registrados na compra. |
| `Pedido.status()` | Consulta o status que está no topo da pilha. |
| `Pedido.historico()` | Retorna um iterador sobre uma cópia dos status, do mais antigo ao mais recente. |
| `Pedido.avancarStatus()` | Determina a etapa seguinte e a empilha no histórico. Um pedido entregue encerra o fluxo. |
| `ItemPedido(nome, quantidade, precoUnitario)` | Cria o registro imutável do item, preservando os dados da compra mesmo após edições no catálogo. Os métodos `nome()`, `quantidade()` e `precoUnitario()` retornam os valores registrados. |
| `StatusPedido(descricao)` e `toString()` | Associam cada estado à descrição exibida na interface e retornam esse texto. |

### Frete e notificações

| Classe e método | Função |
| --- | --- |
| `Frete.calcularTotal(subtotal)` | Define o contrato para calcular o valor final a partir do subtotal. |
| `FreteNormal.calcularTotal(subtotal)` | Acrescenta R$ 30,00. |
| `FreteExpresso.calcularTotal(subtotal)` | Acrescenta R$ 60,00. |
| `ObservadorPedido.statusAlterado(pedido)` | Define o método que a loja chama para anunciar a criação ou o novo status de um pedido. |
| `NotificacaoPedido(destinatario, moeda, registrar)` | Configura o destinatário, o formato monetário e o destino da mensagem. |
| `NotificacaoPedido.statusAlterado(pedido)` | Monta a mensagem com os dados do pedido e a encaminha ao destino configurado. |

### JanelaLoja

| Método | Função |
| --- | --- |
| `exibir()` | Monta o `JFrame`, conecta botões e seletores aos serviços da loja, inscreve os observadores e mostra a janela. |
| `freteSelecionado()` | Retorna a estratégia correspondente à modalidade escolhida. |
| `valorFrete(frete)` | Calcula a tarifa a partir de um subtotal zero e formata o valor em reais. |
| `abrirFormularioProduto(janela, selecionado)` | Abre o cadastro ou carrega os dados do produto para edição. Valida os valores digitados e atualiza os controles da janela. |
| `produtoSelecionado()` | Retorna o produto selecionado no catálogo. |
| `adicionarAoCarrinho()` | Pede ao carrinho que adicione uma unidade e atualiza a lista exibida em caso de sucesso. |
| `finalizarCompra(janela)` | Envia o carrinho à loja, exibe aviso se o estoque for insuficiente e limpa a lista após uma compra bem-sucedida. |
| `atualizarCompra()` | Atualiza disponibilidade, subtotal, total com frete e estado dos botões de compra. |
| `atualizarStatus(pedido)` | Mostra o status do pedido e ajusta o botão de avanço conforme a fila. |
| `registrar(mensagem)` | Acrescenta uma linha ao histórico de notificações e desloca a visualização até ela. |
