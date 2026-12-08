package io.github.kathukyabrian.dto.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MpesaAccountBalanceResult {
    @JsonProperty("Result")
    private MpesaAccountBalanceResultItem result;
}
