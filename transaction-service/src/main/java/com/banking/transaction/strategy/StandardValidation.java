package com.banking.transaction.strategy;

import com.banking.transaction.dto.AccountDto;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StandardValidation implements ValidationStrategy {
    @Override
    public boolean validate(AccountDto sourceAccount, BigDecimal amount) {
        return sourceAccount != null
                && "ACTIVE".equalsIgnoreCase(sourceAccount.status())
                && amount != null
                && amount.signum() > 0
                && sourceAccount.balance().compareTo(amount) >= 0;
    }
}
