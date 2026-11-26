package loja.model;

import java.math.BigDecimal;

public final class FreteNormal implements Frete {
    private static final BigDecimal TAXA = new BigDecimal("30.00");

    @Override
    public BigDecimal calcularTotal(BigDecimal subtotal) {
        return subtotal.add(TAXA);
    }
}
