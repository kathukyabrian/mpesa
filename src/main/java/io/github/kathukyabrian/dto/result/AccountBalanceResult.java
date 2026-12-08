package io.github.kathukyabrian.dto.result;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AccountBalanceResult {
    private String code;
    private boolean success;
    private String description;
    private String originatorConversationId;
    private String conversationId;
    private List<Map<String, Object>> accounts;
}
