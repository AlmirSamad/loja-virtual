package loja.model;

import java.math.BigDecimal;

@FunctionalInterface
public interface Frete {
    BigDecimal calcularTotal(BigDecimal subtotal);
}
