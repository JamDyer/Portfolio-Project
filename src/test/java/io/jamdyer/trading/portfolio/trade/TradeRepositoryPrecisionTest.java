package io.jamdyer.trading.portfolio.trade;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TradeRepositoryPrecisionTest {

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsPriceAndQuantityWithoutLosingDecimalPrecision() {
        BigDecimal quantity = new BigDecimal("0.123456789012345678");
        BigDecimal price = new BigDecimal("12345.123456789012345678");

        Trade savedTrade = tradeRepository.save(
                new Trade("BTC-USD", quantity, price, Trade.TradeSide.BUY));
        entityManager.flush();
        Trade persistedTrade = tradeRepository.findById(savedTrade.getId()).orElseThrow();

        assertEquals(quantity, persistedTrade.getQuantity());
        assertEquals(price, persistedTrade.getPrice());
    }
}
