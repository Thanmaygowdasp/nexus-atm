
package com.nexus.atm.service;

import com.nexus.atm.dto.CustomerLoginRequest;
import com.nexus.atm.dto.CustomerRegistrationRequest;
import com.nexus.atm.entity.Customer;
import com.nexus.atm.entity.Transaction;
import com.nexus.atm.repository.CustomerRepository;
import com.nexus.atm.repository.TransactionRepository;
import com.nexus.atm.security.PinService;
import com.nexus.atm.dto.ChangePinRequest;
import com.nexus.atm.service.AtmService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PinService pinService;
    private final TransactionRepository transactionRepository;
    private final AtmService atmService;

    public CustomerService(
            CustomerRepository customerRepository,
            PinService pinService,
            TransactionRepository transactionRepository,
            AtmService atmService) {

        this.customerRepository = customerRepository;
        this.pinService = pinService;
        this.transactionRepository = transactionRepository;
        this.atmService = atmService;
    }

    // Customer registration
    public Customer createCustomer(CustomerRegistrationRequest request) {

        if (request.getPin() == null ||
                !request.getPin().matches("\\d{4}")) {
            throw new IllegalArgumentException(
                    "PIN must contain exactly 4 digits");
        }

        Customer customer = new Customer();

        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setAccountNumber(request.getAccountNumber());
        customer.setBalance(0.0);

        String hashedPin = pinService.hashPin(request.getPin());
        customer.setPinHash(hashedPin);

        return customerRepository.save(customer);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Customer login
    public boolean authenticateCustomer(CustomerLoginRequest request) {

        Customer customer = customerRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElse(null);

        if (customer == null || customer.getPinHash() == null) {
            return false;
        }

        return pinService.verifyPin(
                request.getPin(),
                customer.getPinHash());
    }
    //change pin
    public boolean changePin(ChangePinRequest request) {

        Customer customer = customerRepository
            .findByAccountNumber(request.getAccountNumber())
            .orElse(null);

        if (customer == null) {
            return false;
        }
 
        if (!pinService.verifyPin(
            request.getOldPin(), customer.getPinHash())) {
            return false;
        }

        if (request.getNewPin() == null ||
                !request.getNewPin().matches("\\d{4}")) {
            throw new IllegalArgumentException(
                    "New PIN must contain exactly 4 digits");
        }

        customer.setPinHash(pinService.hashPin(request.getNewPin()));

        customerRepository.save(customer);

        return true;
    }

    // Balance inquiry
    public double getBalance(String accountNumber) {

        Customer customer = customerRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        return customer.getBalance();
    }

    // Deposit money
    public double deposit(String accountNumber, double amount) {

        Customer customer = customerRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        customer.setBalance(customer.getBalance() + amount);
        customerRepository.save(customer);
        atmService.addCash(amount);

        saveTransaction(accountNumber, "DEPOSIT", amount);

        return customer.getBalance();
    }
    public List<Transaction> getTransactions(String accountNumber) {

        return transactionRepository
            .findByAccountNumberOrderByTransactionDateDesc(accountNumber);
    }   

    // Withdraw money
    public double withdraw(String accountNumber, double amount) {

        Customer customer = customerRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (customer.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        if (!atmService.removeCash(amount)) {
            throw new RuntimeException("Insufficient ATM cash");
        }

        customer.setBalance(customer.getBalance() - amount);
        customerRepository.save(customer);

        saveTransaction(accountNumber, "WITHDRAWAL", amount);

        return customer.getBalance();
    }

    // Save transaction details
    private void saveTransaction(
            String accountNumber,
            String type,
            double amount) {

        Transaction transaction = new Transaction();

        transaction.setAccountNumber(accountNumber);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);
    }
}
