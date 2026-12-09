package io.jamdyer.trading.portfolio.position;

import java.math.BigDecimal;

import lombok.Getter;

@Getter
public class Position {

    private String symbol;
    private BigDecimal quantity;

    public Position(String symbol, BigDecimal quantity) {
        this.symbol = symbol;
        this.quantity = quantity;
    }

}
