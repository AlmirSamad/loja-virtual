package loja.model;

import java.math.BigDecimal;

public record ItemPedido(String nome, int quantidade, BigDecimal precoUnitario) {}
