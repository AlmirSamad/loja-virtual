package loja.model;

import java.math.BigDecimal;

public final class FreteExpresso implements Frete {
    private static final BigDecimal TAXA = new BigDecimal("60.00");

    @Override
    public BigDecimal calcularTotal(BigDecimal subtotal) {
        return subtotal.add(TAXA);
    }
}
