package models.rest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;


@Builder(toBuilder = true)
@JsonIgnoreProperties({"depositAmount", "transactionId"})
public record DepositJsonResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("accountNumber")
        String accountNumber,
        @JsonProperty("balance")
        BigDecimal balance,
        @JsonProperty("transactions")
        List<TransactionJson> transactions
) implements BaseModel {
}
