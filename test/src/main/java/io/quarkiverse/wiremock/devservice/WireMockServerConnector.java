package io.quarkiverse.wiremock.devservice;

import io.quarkus.test.common.QuarkusTestResourceConfigurableLifecycleManager;

/**
 * Lifecycle manager for the {@code MATCHING_RESOURCES}-scoped {@link ConnectWireMock} carrier annotation.
 * <p>
 * See {@link AbstractWireMockServerConnector} for why this class exists separately from
 * {@link WireMockServerConnectorGlobal}.
 */
public class WireMockServerConnector extends AbstractWireMockServerConnector
        implements QuarkusTestResourceConfigurableLifecycleManager<ConnectWireMock> {

    @Override
    public void init(ConnectWireMock annotation) {
        initRestClient(annotation.restClient());
    }
}
