package api.requests.skelethon.step;

import api.spec.RequestSpecs;
import api.spec.ResponseSpecs;
import config.Config;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import lombok.NonNull;
import models.rest.TransferJson;
import models.rest.FraudTransferJsonResponse;
import org.apache.http.HttpStatus;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;

public class TransferStep {

    public static FraudTransferJsonResponse transferWithFraudCheck(@NonNull String username, @NonNull TransferJson transfer) {
        int timeout = Config.getInstance().fraudTransferTimeoutMillis();
        var client = HttpClientConfig.httpClientConfig()
            .setParam("http.connection.timeout", timeout)
            .setParam("http.socket.timeout", timeout);
        return new ValidatedCrudRequester<FraudTransferJsonResponse>(
            RequestSpecs.authAsUser(username).config(RestAssuredConfig.config().httpClient(client)),
            Endpoint.ACCOUNTS_TRANSFER_WITH_FRAUD_CHECK,
            ResponseSpecs.OK
        ).post(transfer);
    }

    public static void transfer(@NonNull String username, @NonNull TransferJson transfer) {
        new ValidatedCrudRequester<>(
                RequestSpecs.authAsUser(username),
                Endpoint.ACCOUNTS_TRANSFER,
                ResponseSpecs.OK
        ).post(transfer);
    }

    public static void transferExpectingError(@NonNull String username, @NonNull TransferJson transfer, @NonNull String errorMessage) {
        new CrudRequester(
                RequestSpecs.authAsUser(username),
                Endpoint.ACCOUNTS_TRANSFER,
                ResponseSpecs.errorWithText(
                        HttpStatus.SC_BAD_REQUEST,
                        errorMessage
                )).post(transfer);
    }
}
