package io.jamdyer.trading.portfolio.marketdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class CryptoMarketDataClientTest {

    private MockRestServiceServer server;
    private CryptoMarketDataClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CryptoMarketDataClient(builder, "http://localhost:8000");
    }

    @Test
    void getCryptoQuoteMapsTheMarketDataResponse() {
        server.expect(requestTo("http://localhost:8000/api/quotes/crypto/BTC-USD"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "asset_type": "crypto",
                          "symbol": "BTC-USD",
                          "price": "67123.450000000000000001",
                          "currency": "USD",
                          "source": "kraken",
                          "as_of": "2026-12-02T15:00:00+00:00"
                        }
                        """, MediaType.APPLICATION_JSON));

        MarketDataQuote quote = client.getCryptoQuote("BTC-USD");

        assertEquals(new BigDecimal("67123.450000000000000001"), quote.price());
        assertEquals("USD", quote.currency());
        assertEquals("kraken", quote.source());
        server.verify();
    }

    @Test
    void getCryptoQuoteReportsUnknownPairs() {
        server.expect(requestTo("http://localhost:8000/api/quotes/crypto/NOTREAL-USD"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> client.getCryptoQuote("NOTREAL-USD"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        server.verify();
    }
}
