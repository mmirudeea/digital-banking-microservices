package com.banking.transaction.state;

import com.banking.transaction.model.Transaction;

public interface TransactionState {
    void handle(Transaction tx);
    String getStatus();
}
