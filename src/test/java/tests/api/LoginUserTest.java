package tests.api;

import api.APIVersion;
import models.rest.UserRole;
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

import static api.dao.comparison.DatabaseAssertions.assertThatUser;

@APIVersion(versions = {"with_validation_fix", "with_database", "with_database_with_fix"})
@RestTest
public class LoginUserTest {

    @Test
    public void adminCanGenerateAuthTokenTest() {
        String token = new AuthRequester(
                RequestSpecs.defaultSpec(),
                Endpoint.AUTH_LOGIN,
                ResponseSpecs.OK
        ).login(AdminConstants.LOGIN, AdminConstants.PASSWORD);

        Assertions.assertNotNull(token);
        assertThatUser(AdminConstants.LOGIN).hasRole(UserRole.ADMIN);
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
        assertThatUser(user.username()).hasRole(user.role());
    }
}