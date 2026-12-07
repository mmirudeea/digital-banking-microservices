package com.banking.transaction.state;

import com.banking.transaction.model.Transaction;

public class PendingState implements TransactionState {
    @Override
    public void handle(Transaction tx) {
        tx.setState(tx.isValid() ? new SuccessfulState() : new RejectedState());
    }

    @Override
    public String getStatus() { return "PENDING"; }
}
