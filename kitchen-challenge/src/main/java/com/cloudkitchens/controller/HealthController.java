package com.cloudkitchens.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {
    
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "service", "Kitchen Challenge",
            "message", "Service is running correctly"
        );
    }
    
    @GetMapping("/test")
    public Map<String, String> test() {
        return Map.of(
            "message", "Kitchen Challenge API is working",
            "endpoints", "/api/simulate (requires valid auth token)",
            "note", "Use a valid CloudKitchens auth token for simulation"
        );
    }
}
