package tests.api;

import api.APIVersion;
import api.dao.comparison.DatabaseAssertions;
import api.ApiErrors;
import api.spec.RequestSpecs;
import api.spec.ResponseSpecs;
import jupiter.annotation.ApiLogin;
import jupiter.annotation.User;
import jupiter.annotation.meta.RestTest;
import models.comparison.ModelAssertions;
import models.rest.CreateUserJsonResponse;
import models.rest.CustomerProfileJsonResponse;
import models.rest.UpdateUserNameRequest;
import org.apache.http.HttpStatus;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.skelethon.step.UserStep;

import java.util.stream.Stream;

@APIVersion(versions = {"with_validation_fix", "with_database", "with_database_with_fix"})
@RestTest
public class UpdateUserNameTest {
    private final DatabaseAssertions database = new DatabaseAssertions();

    // ---------- positives ----------
    @User
    @ApiLogin
    @ParameterizedTest
    @ValueSource(strings = {
            "I I",
            "John Smith",
            "JohnJohnJohn SmithSmithSmith"
    })
    public void updateNameWithValidValueTest(String name, CreateUserJsonResponse user) {
        new ValidatedCrudRequester<>(
                RequestSpecs.authAsUser(user.username()),
                Endpoint.CUSTOMER_PROFILE_UPDATE,
                ResponseSpecs.OK
        ).update(new UpdateUserNameRequest(name));

        CustomerProfileJsonResponse profile = UserStep.getProfile(user.username());
        Assertions.assertThat(profile.name()).isEqualTo(name);
        database.verifyName(user.id(), name);
    }

    // ---------- negatives: invalid name ----------
    public static Stream<Arguments> invalidNames() {
        return Stream.of(
                Arguments.of("John", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John John John ", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John  John", ApiErrors.Profile.INVALID_NAME),
                Arguments.of(" John John", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John-John", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John 1", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("        ", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John  ", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John John1", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("John John%", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("[\"John\",\"Smith\"]", ApiErrors.Profile.INVALID_NAME),
                Arguments.of("123", ApiErrors.Profile.INVALID_NAME)
        );
    }

    @User
    @ApiLogin
    @ParameterizedTest()
    @MethodSource("invalidNames")
    public void updateNameWithInvalidValueTest(String name, String errorValue, CreateUserJsonResponse user) {
        new CrudRequester(
                RequestSpecs.authAsUser(user.username()),
                Endpoint.CUSTOMER_PROFILE_UPDATE,
                ResponseSpecs.errorWithText(HttpStatus.SC_BAD_REQUEST, errorValue))
                .update(new UpdateUserNameRequest(name));

        CustomerProfileJsonResponse profile = UserStep.getProfile(user.username());
        ModelAssertions.assertThatModels(profile, user).match();
        database.verifyUser(user);
    }
}
