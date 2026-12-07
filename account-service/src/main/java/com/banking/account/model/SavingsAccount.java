package com.banking.account.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {
    protected SavingsAccount() {}
    public SavingsAccount(Long customerId, BigDecimal balance) { super(customerId, balance); }
    @Override
    public String getAccountType() { return "SAVINGS"; }
}
