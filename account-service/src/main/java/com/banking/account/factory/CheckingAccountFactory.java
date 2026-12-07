package com.banking.account.factory;

import com.banking.account.model.Account;
import com.banking.account.model.CheckingAccount;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class CheckingAccountFactory extends AccountFactory {
    @Override
    public String supportedType() { return "CHECKING"; }
    @Override
    public Account createAccount(Long customerId, BigDecimal initialBalance) {
        return new CheckingAccount(customerId, initialBalance);
    }
}
