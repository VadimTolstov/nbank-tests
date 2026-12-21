package tests.api;

import api.APIVersion;
import models.rest.UserRole;
import api.dao.comparison.DatabaseAssertions;
import api.spec.RequestSpecs;
import api.spec.ResponseSpecs;
import jupiter.annotation.AdminApiLogin;
import jupiter.annotation.meta.RestTest;
import models.rest.AdminConstants;
import models.rest.CreateUserJsonRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.AuthRequester;
import api.requests.skelethon.step.AdminStep;

@APIVersion(versions = {"with_validation_fix", "with_database", "with_database_with_fix"})
@RestTest
public class LoginUserTest {
    private final DatabaseAssertions database = new DatabaseAssertions();

    @Test
    public void adminCanGenerateAuthTokenTest() {
        String token = new AuthRequester(
                RequestSpecs.defaultSpec(),
                Endpoint.AUTH_LOGIN,
                ResponseSpecs.OK
        ).login(AdminConstants.LOGIN, AdminConstants.PASSWORD);

        Assertions.assertNotNull(token);
        database.verifyRole(AdminConstants.LOGIN, UserRole.ADMIN);
    }

    @AdminApiLogin
    @Test
    public void userCanGenerateAuthTokenTest() {
        CreateUserJsonRequest user = AdminStep.createUser();

        String token = new AuthRequester(
                RequestSpecs.defaultSpec(),
                Endpoint.AUTH_LOGIN,
                ResponseSpecs.OK
        ).login(user.username(), user.password());

        Assertions.assertNotNull(token);
        database.verifyRole(user.username(), user.role());
    }
}