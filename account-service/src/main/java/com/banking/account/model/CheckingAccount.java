package com.banking.account.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CHECKING")
public class CheckingAccount extends Account {
    protected CheckingAccount() {}
    public CheckingAccount(Long customerId, BigDecimal balance) { super(customerId, balance); }
    @Override
    public String getAccountType() { return "CHECKING"; }
}
