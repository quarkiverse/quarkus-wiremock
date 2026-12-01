package io.quarkiverse.wiremock.devservice;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

import com.github.tomakehurst.wiremock.client.WireMock;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Proves the switch from {@code @QuarkusTestResource} to {@code @WithTestResource(scope = MATCHING_RESOURCES)} on
 * {@link ConnectWireMock} does not break the base-class usage pattern it has always supported &mdash; a usage
 * squarely <em>inside</em> the test class hierarchy, which has nothing to do with the module-wide leak
 * {@link ScopeLeakTest} guards against.
 * <p>
 * Regression test for <a href="https://github.com/quarkiverse/quarkus-wiremock/issues/303">issue #303</a>.
 */
@QuarkusTest
class InheritedConnectWireMockTest extends InheritedConnectWireMockBase {

    WireMock wiremock;

    @Test
    void connectorAppliesThroughBaseClass() {
        assertNotNull(wiremock);
        assertTrue(ConfigProvider.getConfig()
                .getOptionalValue("quarkus.rest-client.inherited-api.url", String.class)
                .isPresent());
    }
}
