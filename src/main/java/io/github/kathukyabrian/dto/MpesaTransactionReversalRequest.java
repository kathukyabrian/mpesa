package io.github.kathukyabrian.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MpesaTransactionReversalRequest {
    @JsonProperty("Initiator")
    private String initiator;

    @JsonProperty("SecurityCredential")
    private String securityCredential;

    @JsonProperty("CommandID")
    private String commandId = "TransactionReversal";

    @JsonProperty("TransactionID")
    private String transactionId;

    @JsonProperty("Amount")
    private String amount;

    @JsonProperty("ReceiverParty")
    private String receiverParty;

    @JsonProperty("RecieverIdentifierType")
    private String receiverIdentifierType = "11";

    @JsonProperty("Remarks")
    private String remarks = "ok";

    @JsonProperty("QueueTimeOutURL")
    private String queueTimeOutUrl;

    @JsonProperty("ResultURL")
    private String resultUrl;
}
