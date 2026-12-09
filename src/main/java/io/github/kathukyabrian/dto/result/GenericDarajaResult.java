package io.github.kathukyabrian.dto.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class GenericDarajaResult {
    @JsonProperty("Result")
    private GenericDarajaResultItem result;
}
