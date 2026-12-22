package jupiter.extension;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import config.Config;
import jupiter.annotation.FraudCheckMock;
import models.rest.FraudCheckJsonResponse;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.platform.commons.support.AnnotationSupport;

import static com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder.okForJson;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

public class FraudCheckWireMockExtension implements BeforeEachCallback, AfterTestExecutionCallback,
    AfterEachCallback, ParameterResolver {
    private static final ExtensionContext.Namespace NAMESPACE =
        ExtensionContext.Namespace.create(FraudCheckWireMockExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), FraudCheckMock.class)
            .or(() -> AnnotationSupport.findAnnotation(context.getRequiredTestClass(), FraudCheckMock.class))
            .ifPresent(config -> {
                WireMockServer server = new WireMockServer(wireMockConfig().port(config.port()));
                server.start();
                context.getStore(NAMESPACE).put(WireMockServer.class, server);
                context.getStore(NAMESPACE).put(FraudCheckMock.class, config);
                var model = model(config);
                context.getStore(NAMESPACE).put(FraudCheckJsonResponse.class, model);
                server.stubFor(post(urlPathMatching(config.endpoint())).willReturn(response(config, model)));
            });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType().equals(FraudCheckJsonResponse.class)
            && context.getStore(NAMESPACE).get(FraudCheckJsonResponse.class) != null;
    }

    @Override
    public FraudCheckJsonResponse resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return context.getStore(NAMESPACE).get(FraudCheckJsonResponse.class, FraudCheckJsonResponse.class);
    }

    private FraudCheckJsonResponse model(FraudCheckMock config) {
        return new FraudCheckJsonResponse(
            config.status(),
            config.decision(),
            config.riskScore(),
            config.reason(),
            config.requiresManualReview(),
            config.additionalVerificationRequired()
        );
    }

    private ResponseDefinitionBuilder response(FraudCheckMock config, FraudCheckJsonResponse model) {
        return switch (config.failure()) {
            case NONE -> okForJson(model);
            case TIMEOUT -> okForJson(model).withFixedDelay(Config.getInstance().fraudDelayMillis());
            case CONNECTION_RESET -> aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER);
            case HTTP_ERROR -> okForJson(model).withStatus(503);
        };
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        var store = context.getStore(NAMESPACE);
        var config = store.get(FraudCheckMock.class, FraudCheckMock.class);
        if (config != null) {
            store.get(WireMockServer.class, WireMockServer.class)
                .verify(postRequestedFor(urlPathMatching(config.endpoint())));
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        var server = context.getStore(NAMESPACE).remove(WireMockServer.class, WireMockServer.class);
        if (server != null) {
            server.stop();
        }
    }

    public String getBaseUrl() {
        var context = TestsMethodContextExtension.context();
        if (context == null) {
            return null;
        }
        var server = context.getStore(NAMESPACE).get(WireMockServer.class, WireMockServer.class);
        return server == null ? null : "http://host.docker.internal:" + server.port();
    }
}
