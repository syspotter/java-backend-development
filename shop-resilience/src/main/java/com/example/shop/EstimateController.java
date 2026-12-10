package com.example.shop;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstimateController {

    private final DeliveryEstimates estimates;

    public EstimateController(DeliveryEstimates estimates) {
        this.estimates = estimates;
    }

    @GetMapping("/api/delivery-estimate")
    DeliveryEstimates.Estimate estimate(@RequestParam String pincode) {
        return estimates.estimate(pincode);
    }
}
