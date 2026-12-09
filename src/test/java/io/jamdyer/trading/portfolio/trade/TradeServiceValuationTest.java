package io.jamdyer.trading.portfolio.trade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import io.jamdyer.trading.portfolio.marketdata.CryptoMarketDataClient;
import io.jamdyer.trading.portfolio.marketdata.MarketDataQuote;
import io.jamdyer.trading.portfolio.portfolio.Portfolio;
import io.jamdyer.trading.portfolio.portfolio.PortfolioRepository;
import io.jamdyer.trading.portfolio.position.PositionValuation;
import io.jamdyer.trading.portfolio.user.CurrentUserService;

import org.junit.jupiter.api.Test;

class TradeServiceValuationTest {

    @Test
    void valuesOwnedPositionsUsingCryptoMarketQuotes() {
        TradeRepository tradeRepository = mock(TradeRepository.class);
        PortfolioRepository portfolioRepository = mock(PortfolioRepository.class);
        CurrentUserService currentUserService = mock(CurrentUserService.class);
        CryptoMarketDataClient marketDataClient = mock(CryptoMarketDataClient.class);
        Portfolio portfolio = mock(Portfolio.class);
        Trade firstTrade = mock(Trade.class);
        Trade secondTrade = mock(Trade.class);

        when(currentUserService.getId()).thenReturn(7);
        when(portfolioRepository.findByIdAndUserId(12, 7)).thenReturn(Optional.of(portfolio));
        when(tradeRepository.findByPortfolioId(12)).thenReturn(List.of(firstTrade, secondTrade));
        when(firstTrade.getSymbol()).thenReturn("BTC-USD");
        when(firstTrade.getSide()).thenReturn(Trade.TradeSide.BUY);
        when(firstTrade.getQuantity()).thenReturn(new BigDecimal("0.1"));
        when(secondTrade.getSymbol()).thenReturn("BTC-USD");
        when(secondTrade.getSide()).thenReturn(Trade.TradeSide.BUY);
        when(secondTrade.getQuantity()).thenReturn(new BigDecimal("0.2"));
        when(marketDataClient.getCryptoQuote("BTC-USD")).thenReturn(
                new MarketDataQuote(
                        "crypto",
                        "BTC-USD",
                        new BigDecimal("60000.123456789012345678"),
                        "USD",
                        "kraken",
                        "2026-12-02T15:00:00+00:00"));

        TradeService tradeService = new TradeService(
                tradeRepository,
                portfolioRepository,
                currentUserService,
                marketDataClient);

        List<PositionValuation> valuations = tradeService.getPositionValuations(12);

        assertEquals(1, valuations.size());
        assertEquals("BTC-USD", valuations.get(0).symbol());
        assertEquals(new BigDecimal("0.3"), valuations.get(0).quantity());
        assertEquals(
                new BigDecimal("60000.123456789012345678"),
                valuations.get(0).marketPrice());
        assertEquals(
                new BigDecimal("18000.0370370367037037034"),
                valuations.get(0).marketValue());
        assertEquals("USD", valuations.get(0).currency());
    }
}
