package io.github.kathukyabrian.dto.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MpesaAccountBalanceResultItem {
    @JsonProperty("ResultType")
    private String resultType;

    @JsonProperty("ResultCode")
    private String resultCode;

    @JsonProperty("ResultDesc")
    private String resultDesc;

    @JsonProperty("OriginatorConversationID")
    private String originatorConversationId;

    @JsonProperty("ConversationID")
    private String conversationId;

    @JsonProperty("TransactionID")
    private String transactionId;

    @JsonProperty("ResultParameters")
    private MpesaAccountBalanceResultParameter resultParameters;
}
