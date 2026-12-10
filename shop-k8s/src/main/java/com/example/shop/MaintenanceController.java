package com.example.shop;

import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

// Lets one pod take itself out of the load balancer, for example during a long cache rebuild.
@RestController
public class MaintenanceController {

    private final ApplicationEventPublisher events;

    public MaintenanceController(ApplicationEventPublisher events) {
        this.events = events;
    }

    @PostMapping("/api/maintenance/{mode}")
    public String maintenance(@PathVariable String mode) {
        ReadinessState state = mode.equals("on") ? ReadinessState.REFUSING_TRAFFIC : ReadinessState.ACCEPTING_TRAFFIC;
        AvailabilityChangeEvent.publish(events, this, state);
        return "readiness: " + state;
    }
}
