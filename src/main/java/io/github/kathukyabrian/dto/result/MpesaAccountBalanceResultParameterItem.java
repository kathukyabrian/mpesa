package io.github.kathukyabrian.dto.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MpesaAccountBalanceResultParameterItem {
    @JsonProperty("Key")
    private String key;

    @JsonProperty("Value")
    private String value;
}
