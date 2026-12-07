package com.banking.account.controller;

import com.banking.account.model.Account;
import com.banking.account.model.Customer;
import com.banking.account.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingAccountController {
    private final AccountService accountService;

    public BankingAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    public record CreateCustomerRequest(String name, String email) {}
    public record CreateAccountRequest(Long customerId, String type, BigDecimal initialBalance) {}
    public record AmountRequest(BigDecimal amount) {}
    public record StatusRequest(String status) {}

    @PostMapping("/customers")
    public ResponseEntity<Customer> createCustomer(@RequestBody CreateCustomerRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createCustomer(req.name(), req.email()));
    }

    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return accountService.getAllCustomers();
    }

    @GetMapping("/customers/{id}")
    public Customer getCustomer(@PathVariable Long id) {
        return accountService.getCustomer(id);
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> createAccount(@RequestBody CreateAccountRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(req.customerId(), req.type(), req.initialBalance()));
    }

    @GetMapping("/accounts")
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/accounts/{id}")
    public Account getAccount(@PathVariable Long id) {
        return accountService.getAccount(id);
    }

    @GetMapping("/accounts/customer/{customerId}")
    public List<Account> getCustomerAccounts(@PathVariable Long customerId) {
        return accountService.getAccountsByCustomer(customerId);
    }

    @PatchMapping("/accounts/{id}/status")
    public Account updateStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        return accountService.updateStatus(id, req.status());
    }

    @PostMapping("/accounts/{id}/debit")
    public Account debit(@PathVariable Long id, @RequestBody AmountRequest req) {
        return accountService.debit(id, req.amount());
    }

    @PostMapping("/accounts/{id}/credit")
    public Account credit(@PathVariable Long id, @RequestBody AmountRequest req) {
        return accountService.credit(id, req.amount());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Object> handleErrors(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}