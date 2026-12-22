
package com.nexus.atm.controller;

import com.nexus.atm.service.AtmService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/atm")
public class AtmCashController {

    private final AtmService atmService;

    public AtmCashController(AtmService atmService) {
        this.atmService = atmService;
    }

    @GetMapping("/cash")
    public Map<String, Object> getCashStatus() {
        return Map.of(
            "availableCash", atmService.getAvailableCash(),
            "status", atmService.getCashStatus()
        );
    }
}
