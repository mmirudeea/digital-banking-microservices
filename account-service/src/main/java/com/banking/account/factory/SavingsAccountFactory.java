package com.banking.account.factory;

import com.banking.account.model.Account;
import com.banking.account.model.SavingsAccount;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class SavingsAccountFactory extends AccountFactory {
    @Override
    public String supportedType() { return "SAVINGS"; }
    @Override
    public Account createAccount(Long customerId, BigDecimal initialBalance) {
        return new SavingsAccount(customerId, initialBalance);
    }
}
