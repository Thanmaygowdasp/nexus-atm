
package com.nexus.atm.controller;

import com.nexus.atm.dto.CustomerRegistrationRequest;
import com.nexus.atm.dto.CustomerLoginRequest;
import com.nexus.atm.entity.Customer;
import com.nexus.atm.entity.Transaction;
import com.nexus.atm.service.CustomerService;
import com.nexus.atm.dto.ChangePinRequest;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Customer login
    @PostMapping("/login")
    public String login(@RequestBody CustomerLoginRequest request) {

        boolean authenticated =
                customerService.authenticateCustomer(request);

        if (authenticated) {
            return "Login successful! Welcome to NEXUS ATM.";
        }

        return "Invalid account number or PIN.";
    }

    // Customer registration
    @PostMapping
    public Customer createCustomer(
            @RequestBody CustomerRegistrationRequest request) {

        return customerService.createCustomer(request);
    }

    // Deposit money
    @PostMapping("/{accountNumber}/deposit")
    public double deposit(
            @PathVariable String accountNumber,
            @RequestParam double amount) {

        return customerService.deposit(accountNumber, amount);
    }

    // Withdraw money
    @PostMapping("/{accountNumber}/withdraw")
    public double withdraw(
            @PathVariable String accountNumber,
            @RequestParam double amount) {

        return customerService.withdraw(accountNumber, amount);
    }
    @PostMapping("/change-pin")
    public String changePin(@RequestBody ChangePinRequest request) {

        boolean changed = customerService.changePin(request);

        if (changed) {
            return "PIN changed successfully!";
        }

        return "Invalid account number or old PIN.";
    }

    // Get all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // Transaction history
    @GetMapping("/{accountNumber}/transactions")
    public List<Transaction> getTransactions(
            @PathVariable String accountNumber) {

        return customerService.getTransactions(accountNumber);
    }

    // Balance inquiry
    @GetMapping("/{accountNumber}/balance")
    public double getBalance(@PathVariable String accountNumber) {
        return customerService.getBalance(accountNumber);
    }
}
