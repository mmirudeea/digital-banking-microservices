package com.banking.transaction.service;

import com.banking.transaction.client.AccountClient;
import com.banking.transaction.config.RabbitConfig;
import com.banking.transaction.dto.AccountDto;
import com.banking.transaction.dto.TransactionEvent;
import com.banking.transaction.model.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import com.banking.transaction.strategy.ValidationStrategy;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final ValidationStrategy validationStrategy;
    private final AccountClient accountClient;
    private final RabbitTemplate rabbitTemplate;

    public TransactionService(TransactionRepository transactionRepository,
                              ValidationStrategy validationStrategy,
                              AccountClient accountClient,
                              RabbitTemplate rabbitTemplate) {
        this.transactionRepository = transactionRepository;
        this.validationStrategy = validationStrategy;
        this.accountClient = accountClient;
        this.rabbitTemplate = rabbitTemplate;
    }
    public Transaction executeTransfer(Long srcId, Long dstId, BigDecimal amount) {
        Transaction tx = new Transaction(srcId, dstId, amount);
        boolean valid = false;
        String reason = "Transfer completed";
        try {
            if (srcId == null || dstId == null || srcId.equals(dstId)) {
                reason = "Source and destination accounts must be valid and distinct";
            } else {
                AccountDto src = accountClient.getAccount(srcId);
                AccountDto dst = accountClient.getAccount(dstId);
                if (dst == null || !"ACTIVE".equalsIgnoreCase(dst.status())) {
                    reason = "Destination account is inactive or missing";
                } else if (!validationStrategy.validate(src, amount)) {
                    reason = "Insufficient funds, invalid amount, or inactive source account";
                } else {
                    accountClient.debit(srcId, amount);
                    try {
                        accountClient.credit(dstId, amount);
                        valid = true;
                    } catch (Exception creditEx) {
                        accountClient.credit(srcId, amount);
                        reason = "Credit failed; source debit was rolled back";
                    }
                }
            }
        } catch (Exception ex) {
            reason = "Transfer error: " + ex.getMessage();
        }
        tx.process(valid, reason);
        Transaction saved = transactionRepository.save(tx);
        TransactionEvent event = new TransactionEvent(
                saved.getId(), saved.getSourceAccountId(), saved.getDestinationAccountId(),
                saved.getAmount(), saved.getStatus(), saved.getReason(), saved.getCreatedAt()
        );
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
        return saved;
    }

    public List<Transaction> getAllTransactions(String status) {
        if (status != null && !status.isBlank()) {
            return transactionRepository.findByStatus(status.toUpperCase());
        }
        return transactionRepository.findAll();
    }

    public List<Transaction> getAccountHistory(Long accountId) {
        return transactionRepository.findBySourceAccountIdOrDestinationAccountId(accountId, accountId);
    }
}
