package com.banking.transaction.dto;

import java.math.BigDecimal;

public record AccountDto(Long id, Long customerId, String accountType, BigDecimal balance, String status) {}
