package com.banking.transaction.state;

import com.banking.transaction.model.Transaction;

public class SuccessfulState implements TransactionState {
    @Override
    public void handle(Transaction tx) {
        throw new IllegalStateException("Transaction is already SUCCESSFUL");
    }

    @Override
    public String getStatus() { return "SUCCESSFUL"; }
}
