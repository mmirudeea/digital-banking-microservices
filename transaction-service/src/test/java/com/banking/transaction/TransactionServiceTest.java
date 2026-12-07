package com.banking.transaction;

import com.banking.transaction.client.AccountClient;
import com.banking.transaction.config.RabbitConfig;
import com.banking.transaction.dto.AccountDto;
import com.banking.transaction.dto.TransactionEvent;
import com.banking.transaction.model.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import com.banking.transaction.service.TransactionService;
import com.banking.transaction.strategy.StandardValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock private TransactionRepository transactionRepository;
    @Mock private AccountClient accountClient;
    @Mock private RabbitTemplate rabbitTemplate;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(
                transactionRepository,
                new StandardValidation(),
                accountClient,
                rabbitTemplate
        );
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void shouldSucceedAndPublishEventWhenFundsSufficient() {
        when(accountClient.getAccount(1L))
                .thenReturn(new AccountDto(1L, 1L, "CHECKING", new BigDecimal("500.00"), "ACTIVE"));
        when(accountClient.getAccount(2L))
                .thenReturn(new AccountDto(2L, 2L, "SAVINGS", new BigDecimal("100.00"), "ACTIVE"));
        Transaction result = transactionService.executeTransfer(1L, 2L, new BigDecimal("150.00"));
        assertEquals("SUCCESSFUL", result.getStatus());
        verify(accountClient).debit(1L, new BigDecimal("150.00"));
        verify(accountClient).credit(2L, new BigDecimal("150.00"));
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.ROUTING_KEY), any(TransactionEvent.class));
    }

    @Test
    void shouldRejectAndPublishEventWhenFundsInsufficient() {
        when(accountClient.getAccount(1L))
                .thenReturn(new AccountDto(1L, 1L, "CHECKING", new BigDecimal("50.00"), "ACTIVE"));
        when(accountClient.getAccount(2L))
                .thenReturn(new AccountDto(2L, 2L, "SAVINGS", new BigDecimal("100.00"), "ACTIVE"));
        Transaction result = transactionService.executeTransfer(1L, 2L, new BigDecimal("150.00"));
        assertEquals("REJECTED", result.getStatus());
        verify(accountClient, never()).debit(any(), any());
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.ROUTING_KEY), any(TransactionEvent.class));
    }
}
