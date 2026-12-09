package io.jamdyer.trading.portfolio.marketdata;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CryptoMarketDataClient {

    private final RestClient restClient;

    public CryptoMarketDataClient(
            RestClient.Builder builder,
            @Value("${market-data-service.base-url:http://localhost:8000}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public MarketDataQuote getCryptoQuote(String symbol) {
        try {
            MarketDataQuote quote = restClient.get()
                    .uri("/api/quotes/crypto/{symbol}", symbol)
                    .retrieve()
                    .body(MarketDataQuote.class);

            if (quote == null
                    || !"crypto".equals(quote.assetType())
                    || quote.price() == null
                    || quote.price().signum() <= 0
                    || quote.currency() == null
                    || quote.asOf() == null
                    || !symbol.equalsIgnoreCase(quote.symbol())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Market data service returned an invalid quote");
            }

            return quote;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Crypto quote not found",
                        exception);
            }
            if (exception.getStatusCode().value() == 422) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "Invalid crypto pair",
                        exception);
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Market data service returned an error",
                    exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Market data service is unavailable",
                    exception);
        }
    }
}
