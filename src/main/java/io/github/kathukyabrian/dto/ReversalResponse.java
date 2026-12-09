package io.github.kathukyabrian.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReversalResponse {
    private String merchantRequestId;
    private String responseCode;
    private String responseDescription;
    private boolean success;
}
