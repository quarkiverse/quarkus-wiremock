package io.quarkiverse.wiremock.devservice;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Arrays;

import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Proves the scoping difference between {@link ConnectWireMock} (default {@code MATCHING_RESOURCES} scope) and
 * {@link ConnectWireMockGlobal} ({@code GLOBAL} scope) from the outside: this class carries neither annotation
 * itself, does not extend {@link ConnectWireMockRestrictedHolder} or {@link ConnectWireMockGlobalLeakHolder}, and is
 * not referenced by them in any way.
 * <p>
 * Regression test for <a href="https://github.com/quarkiverse/quarkus-wiremock/issues/303">issue #303</a>.
 */
@QuarkusTest
class ScopeLeakTest {

    @Test
    void connectWireMockDoesNotLeakModuleWide() {
        // @ConnectWireMock on ConnectWireMockRestrictedHolder carries MATCHING_RESOURCES scope, which is only
        // collected from classes inside the currently running test's hierarchy, so the "leaky-restricted-api"
        // redirect must NOT apply to this unrelated class. This is the same behavior @ConnectWireMock has always
        // had, on every Quarkus version.
        assertFalse(ConfigProvider.getConfig()
                .getOptionalValue("quarkus.rest-client.leaky-restricted-api.url", String.class)
                .isPresent(),
                "MATCHING_RESOURCES-scoped @ConnectWireMock on an unrelated holder class must not leak module-wide");
    }

    @Test
    void connectWireMockGlobalLeaksRestClientRedirectModuleWide() {
        // @ConnectWireMockGlobal on ConnectWireMockGlobalLeakHolder carries GLOBAL scope: once Quarkus discovers
        // GLOBAL-scoped meta-annotations anywhere in the test folder's index (quarkusio/quarkus#58225, fixing
        // quarkusio/quarkus#58084), WireMockServerConnectorGlobal is activated for the whole module, so the
        // "leaky-global-api" redirect applies here too even though this class never references the holder. This is
        // the intended holder-class pattern.
        //
        // quarkusio/quarkus#58225 is targeted for Quarkus 4.1 (milestone "4.1 - main") and not released yet;
        // a 3.40 backport was declined. So this assertion is skipped against any Quarkus version that doesn't have
        // the fix, rather than failing CI, and only exercises anything real via the ecosystem CI job against
        // Quarkus main. Remove this guard once the module's pinned Quarkus version includes it.
        assumeTrue(quarkusDiscoversMetaAnnotationsOutsideTestClassHierarchy(),
                "requires quarkusio/quarkus#58225, which is not yet in a Quarkus release");

        assertTrue(ConfigProvider.getConfig()
                .getOptionalValue("quarkus.rest-client.leaky-global-api.url", String.class)
                .isPresent(),
                "GLOBAL-scoped @ConnectWireMockGlobal on an unrelated holder class should redirect the REST client module-wide");
    }

    private static boolean quarkusDiscoversMetaAnnotationsOutsideTestClassHierarchy() {
        try {
            Class<?> testResourceManager = Class.forName("io.quarkus.test.common.TestResourceManager");
            return Arrays.stream(testResourceManager.getDeclaredMethods())
                    .anyMatch(method -> method.getName().equals("collectIndexedMetaAnnotations"));
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
