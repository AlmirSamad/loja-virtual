# Sistema de Pedidos – Loja Virtual

## 1. Descrição

Desenvolver uma pequena aplicação em Java que simula a compra de um computador em uma loja virtual. O usuário poderá escolher a modalidade de frete, visualizar o preço total e acompanhar as mudanças de status do pedido.

O projeto utilizará os padrões comportamentais **Strategy e Observer**, além de estruturas de dados.

## 2. Funcionalidades

- Exibir um computador com preço fixo de R$ 3.500,00.
- Escolher entre frete normal (R$ 30,00) e expresso (R$ 60,00).
- Calcular o valor total da compra.
- Realizar um pedido.
- Atualizar e visualizar o status do pedido.
- Exibir notificações sobre as alterações.

## 3. Padrões comportamentais

- **Strategy:** utilizado para alternar entre os cálculos de frete normal e expresso.
- **Observer:** utilizado para notificar o cliente e o administrador quando o status do pedido for alterado.

## 4. Estruturas de dados

- **List/Set:** armazenar os observadores cadastrados.
- **Queue:** organizar os pedidos aguardando processamento.
- **Stack:** armazenar o histórico de alterações do pedido.
- **Iterator:** percorrer as coleções utilizadas no sistema.

## 5. Interface gráfica

A interface será desenvolvida utilizando Java Swing e deverá apresentar:

- Produto e preço.
- Opções de frete.
- Valor total da compra.
- Botão para realizar pedido.
- Status atual e histórico de notificações.

## 6. Tecnologias

- Java
- Java Swing
- Programação Orientada a Objetos
- Padrões Strategy e Observer
- Java Collections Framework
- JFrame

## 7. Objetivo

Demonstrar, por meio de uma aplicação simples, a utilização de dois padrões comportamentais e diferentes estruturas de dados em Java.