package io.quarkiverse.wiremock.devservice;

/**
 * A plain holder class, not extended or otherwise referenced by any test class, carrying
 * {@code @ConnectWireMockGlobal} ({@code GLOBAL} scope). Its mere presence in the test folder's Jandex index is
 * expected to activate the {@code leaky-global-api} redirect for the <strong>whole module</strong>, including for
 * {@link ScopeLeakTest}, which never references this class.
 */
@ConnectWireMockGlobal(restClient = "leaky-global-api")
class ConnectWireMockGlobalLeakHolder {
}
