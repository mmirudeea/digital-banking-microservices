package com.banking.transaction.controller;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public record TransferRequest(Long sourceAccountId, Long destinationAccountId, BigDecimal amount) {}
    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody TransferRequest req) {
        return transactionService.executeTransfer(
                req.sourceAccountId(), req.destinationAccountId(), req.amount()
        );
    }

    @GetMapping
    public List<Transaction> getAll(@RequestParam(required = false) String status) {
        return transactionService.getAllTransactions(status);
    }

    @GetMapping("/account/{accountId}")
    public List<Transaction> getByAccount(@PathVariable Long accountId) {
        return transactionService.getAccountHistory(accountId);
    }
}
