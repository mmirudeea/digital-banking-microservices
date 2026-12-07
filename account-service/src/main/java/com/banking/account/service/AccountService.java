package com.banking.account.service;

import com.banking.account.factory.AccountFactory;
import com.banking.account.model.Account;
import com.banking.account.model.Customer;
import com.banking.account.repository.AccountRepository;
import com.banking.account.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final Map<String, AccountFactory> factories;

    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository,
                          List<AccountFactory> factoryList) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.factories = factoryList.stream()
                .collect(Collectors.toMap(f -> f.supportedType().toUpperCase(), Function.identity()));
    }

    public Customer createCustomer(String name, String email) {
        return customerRepository.save(new Customer(name, email));
    }

    public List<Customer> getAllCustomers() { return customerRepository.findAll(); }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
    }

    public Account createAccount(Long customerId, String type, BigDecimal initialBalance) {
        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }
        AccountFactory factory = factories.get(type.toUpperCase());
        if (factory == null) {
            throw new IllegalArgumentException("Unsupported account type: " + type);
        }
        return accountRepository.save(factory.createAccount(customerId, initialBalance));
    }

    public Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
    }

    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public List<Account> getAllAccounts() { return accountRepository.findAll(); }

    @Transactional
    public Account updateStatus(Long id, String status) {
        Account account = getAccount(id);
        account.setStatus(status.toUpperCase());
        return accountRepository.save(account);
    }

    @Transactional
    public Account debit(Long id, BigDecimal amount) {
        Account account = getAccount(id);
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Account is not ACTIVE");
        }
        account.withdraw(amount);
        return accountRepository.save(account);
    }

    @Transactional
    public Account credit(Long id, BigDecimal amount) {
        Account account = getAccount(id);
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Account is not ACTIVE");
        }
        account.deposit(amount);
        return accountRepository.save(account);
    }
}
