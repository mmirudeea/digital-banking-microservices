package com.banking.account.factory;

import com.banking.account.model.Account;
import java.math.BigDecimal;

public abstract class AccountFactory {
    public abstract String supportedType();
    public abstract Account createAccount(Long customerId, BigDecimal initialBalance);
}
