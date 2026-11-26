# Loja Virtual

Projeto acadêmico da disciplina de **Java com Programação Orientada a Objetos (POO)**. A aplicação simula uma loja virtual com interface desktop em Java Swing.

## Funcionalidades

- Cadastrar, consultar, editar e excluir produtos em janelas dedicadas.
- Adicionar produtos ao carrinho e ajustar as quantidades antes da compra.
- Conferir o subtotal e escolher o frete normal (R$ 30,00) ou expresso (R$ 60,00).
- Realizar pedidos com validação e baixa de estoque.
- Acompanhar o status do pedido e consultar o histórico de notificações.

## Conceitos praticados

O projeto segue o padrão **MVC**. O [modelo](src/loja/model) contém as regras de negócio, o [controller](src/loja/controller) coordena as ações do usuário e a [view](src/loja/view) apresenta a interface Swing.

O modelo aplica **Strategy** ao cálculo do frete e **Observer** às notificações de pedidos. Usa um mapa para as quantidades do carrinho, uma fila para processar pedidos em ordem de chegada e uma pilha para guardar o histórico de status.

## Como executar

Abra o projeto no IntelliJ IDEA, configure o JDK 25 e execute a classe [Main](src/Main.java).

Para consultar os fluxos completos e a referência das classes e métodos, veja o [LEAME.md](LEAME.md).
