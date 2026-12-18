package io.quarkiverse.wiremock.devservice;

import io.quarkus.test.common.QuarkusTestResourceConfigurableLifecycleManager;

/**
 * Lifecycle manager for the {@code GLOBAL}-scoped {@link ConnectWireMockGlobal} carrier annotation.
 * <p>
 * See {@link AbstractWireMockServerConnector} for why this class exists separately from
 * {@link WireMockServerConnector}.
 */
public class WireMockServerConnectorGlobal extends AbstractWireMockServerConnector
        implements QuarkusTestResourceConfigurableLifecycleManager<ConnectWireMockGlobal> {

    @Override
    public void init(ConnectWireMockGlobal annotation) {
        initRestClient(annotation.restClient());
    }
}
