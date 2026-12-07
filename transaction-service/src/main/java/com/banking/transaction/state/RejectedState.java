package com.banking.transaction.state;

import com.banking.transaction.model.Transaction;

public class RejectedState implements TransactionState {
    @Override
    public void handle(Transaction tx) {
        throw new IllegalStateException("Transaction is already REJECTED");
    }

    @Override
    public String getStatus() { return "REJECTED"; }
}
