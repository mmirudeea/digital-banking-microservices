package com.banking.transaction.client;

import com.banking.transaction.dto.AccountDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class AccountClient {
    private final RestClient restClient;

    public AccountClient(@Value("${account.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AccountDto getAccount(Long accountId) {
        return restClient.get().uri("/api/accounts/{id}", accountId).retrieve().body(AccountDto.class);
    }
    public void debit(Long accountId, BigDecimal amount) {
        restClient.post().uri("/api/accounts/{id}/debit", accountId)
                .body(Map.of("amount", amount)).retrieve().toBodilessEntity();
    }

    public void credit(Long accountId, BigDecimal amount) {
        restClient.post().uri("/api/accounts/{id}/credit", accountId)
                .body(Map.of("amount", amount)).retrieve().toBodilessEntity();
    }
}
