
package com.nexus.atm.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class ATMController {

    @GetMapping("/api/atm/status")
    public Map<String, String> getStatus() {

        return Map.of(
            "project", "NEXUS ATM",
            "status", "ONLINE",
            "message", "Next Generation Banking"
        );
    }
}
