package models.rest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties({"timestampAsString", "amountAsDouble"})
public record TransactionJson(
        @JsonProperty("id")
        Long id,
        @JsonProperty("amount")
        BigDecimal amount,
        @JsonProperty("type")
        String type,
        @JsonProperty("timestamp")
        String timestamp,
        @JsonProperty("relatedAccountId")
        Long relatedAccountId
) implements BaseModel {
}
