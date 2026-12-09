package io.github.kathukyabrian.dto.result;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ReversalResult {
    private String code;
    private boolean success;
    private String description;
    private String originatorConversationId;
    private String conversationId;
    private String transactionId;
    private BigDecimal amount;
    private String payer;
    private String payee;
    private String transactionTime;
}
