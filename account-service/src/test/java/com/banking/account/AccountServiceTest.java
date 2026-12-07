package com.banking.account;

import com.banking.account.factory.CheckingAccountFactory;
import com.banking.account.factory.SavingsAccountFactory;
import com.banking.account.model.Account;
import com.banking.account.model.CheckingAccount;
import com.banking.account.model.SavingsAccount;
import com.banking.account.repository.AccountRepository;
import com.banking.account.repository.CustomerRepository;
import com.banking.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private CustomerRepository customerRepository;
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(
                accountRepository,
                customerRepository,
                List.of(new SavingsAccountFactory(), new CheckingAccountFactory())
        );
    }

    @Test
    void shouldCreateSavingsAccountUsingFactoryMethod() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        Account account = accountService.createAccount(1L, "SAVINGS", new BigDecimal("500.00"));
        assertInstanceOf(SavingsAccount.class, account);
        assertEquals("SAVINGS", account.getAccountType());
        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    @Test
    void shouldDebitCheckingAccountWhenBalanceIsSufficient() {
        CheckingAccount checking = new CheckingAccount(1L, new BigDecimal("200.00"));
        when(accountRepository.findById(10L)).thenReturn(Optional.of(checking));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        Account updated = accountService.debit(10L, new BigDecimal("75.00"));
        assertEquals(new BigDecimal("125.00"), updated.getBalance());
    }
}
