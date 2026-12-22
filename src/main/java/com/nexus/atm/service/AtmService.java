
package com.nexus.atm.service;

import org.springframework.stereotype.Service;

@Service
public class AtmService {

    private double availableCash = 10000.0;

    public double getAvailableCash() {
        return availableCash;
    }

    public String getCashStatus() {
        if (availableCash <= 10000) {
            return "LOW CASH";
        }

        return "CASH AVAILABLE";
    }

    public void addCash(double amount) {
        availableCash += amount;
    }

    public boolean removeCash(double amount) {
        if (availableCash < amount) {
            return false;
        }

        availableCash -= amount;
        return true;
    }
}
