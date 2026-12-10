package com.example.inventory;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

@RestController
public class StockController {

    private static final Logger log = LoggerFactory.getLogger(StockController.class);

    private static final Map<String, Stock> STOCK = Map.of(
            "BOOK-1", new Stock("BOOK-1", 25, 49_900),
            "PEN-7", new Stock("PEN-7", 0, 2_500));

    private final ObservationRegistry observations;

    public StockController(ObservationRegistry observations) {
        this.observations = observations;
    }

    @GetMapping("/api/stock/{sku}")
    ResponseEntity<Stock> stock(@PathVariable String sku,
                                @RequestHeader(name = "traceparent", required = false) String traceparent) {
        log.info("stock request for {}, traceparent {}", sku, traceparent);
        Stock stock = Observation.createNotStarted("stock.lookup", observations)
                .highCardinalityKeyValue("sku", sku)
                .observe(() -> lookUp(sku));
        return stock == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(stock);
    }

    private Stock lookUp(String sku) {
        try {
            Thread.sleep(40); // stands in for a database query
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return STOCK.get(sku);
    }

    record Stock(String sku, int available, long unitPaise) {
    }
}
