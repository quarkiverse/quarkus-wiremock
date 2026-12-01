package io.quarkiverse.wiremock.devservice;

/**
 * A plain holder class, not extended or otherwise referenced by any test class, carrying the default
 * {@code @ConnectWireMock} ({@code MATCHING_RESOURCES} scope). Unlike {@link ConnectWireMockGlobalLeakHolder}, its
 * presence must <strong>not</strong> activate the {@code leaky-restricted-api} redirect for unrelated classes such
 * as {@link ScopeLeakTest}.
 */
@ConnectWireMock(restClient = "leaky-restricted-api")
class ConnectWireMockRestrictedHolder {
}
