package io.github.kathukyabrian.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalTransactionReversalRequest {
    private String consumerKey;
    private String consumerSecret;
    private String username;
    private String password;
    private String shortCode;
    private String transactionCode;
    private String amount;
    private String callbackUrl;
}
