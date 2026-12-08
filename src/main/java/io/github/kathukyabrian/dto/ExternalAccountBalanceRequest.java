package io.github.kathukyabrian.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalAccountBalanceRequest {
    private String consumerKey;
    private String consumerSecret;
    private String username;
    private String password;
    private String shortCode;
    private String transactionType;
    private String callbackUrl;
}
