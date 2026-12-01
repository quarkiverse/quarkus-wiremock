package io.quarkiverse.wiremock.devservice;

/**
 * A base test class carrying {@link ConnectWireMock}, the usage pattern
 * <a href="https://github.com/quarkiverse/quarkus-wiremock/issues/303">issue #303</a> is actually about. Extended by
 * {@link InheritedConnectWireMockTest}.
 */
@ConnectWireMock(restClient = "inherited-api")
abstract class InheritedConnectWireMockBase {
}
