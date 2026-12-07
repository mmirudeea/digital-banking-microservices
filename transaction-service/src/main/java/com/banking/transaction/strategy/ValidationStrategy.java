package com.banking.transaction.strategy;

import com.banking.transaction.dto.AccountDto;
import java.math.BigDecimal;

public interface ValidationStrategy {
    boolean validate(AccountDto sourceAccount, BigDecimal amount);
}
