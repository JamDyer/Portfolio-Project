package io.jamdyer.trading.portfolio.trade;

import io.jamdyer.trading.portfolio.portfolio.Portfolio;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Trade {

    public enum TradeSide {
    BUY,
    SELL
};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Integer id;

    @ManyToOne
    private Portfolio portfolio;

    @NotBlank
    private String symbol;
    @Positive
    @Column(nullable = false, precision = 38, scale = 18)
    private BigDecimal quantity;
    @Positive
    @Column(nullable = false, precision = 38, scale = 18)
    private BigDecimal price;
    @Enumerated(EnumType.STRING)
    private TradeSide side;
    private LocalDateTime createdOn;

    public Trade(String symbol, BigDecimal quantity, BigDecimal price, TradeSide side) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.side = side;
        this.createdOn = LocalDateTime.now();
    }
    }
