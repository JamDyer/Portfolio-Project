package io.jamdyer.trading.portfolio.marketdata;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MarketDataQuote(
        @JsonProperty("asset_type") String assetType,
        String symbol,
        BigDecimal price,
        String currency,
        String source,
        @JsonProperty("as_of") String asOf) {
}
