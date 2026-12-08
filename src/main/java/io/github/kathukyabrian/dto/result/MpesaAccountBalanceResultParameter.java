package io.github.kathukyabrian.dto.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class MpesaAccountBalanceResultParameter {
    @JsonProperty("ResultParameter")
   private List<MpesaAccountBalanceResultParameterItem> resultParameter;
}
