package io.jamdyer.trading.portfolio.position;

import java.math.BigDecimal;

public record PositionValuation(
        String symbol,
        BigDecimal quantity,
        BigDecimal marketPrice,
        BigDecimal marketValue,
        String currency,
        String source,
        String asOf) {
}
