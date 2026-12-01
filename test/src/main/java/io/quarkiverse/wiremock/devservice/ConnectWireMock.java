package io.quarkiverse.wiremock.devservice;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.common.WithTestResourceRepeatable;

/**
 * Connects a test class to the WireMock {@code Dev Service}, injecting a
 * {@link com.github.tomakehurst.wiremock.client.WireMock}
 * client and, optionally, redirecting one or more REST clients to it.
 * <p>
 * This annotation only takes effect on the class(es) that actually carry it &mdash; directly, or by extending a base
 * class that does, or via a {@code @TestProfile} class. It carries {@link TestResourceScope#MATCHING_RESOURCES},
 * so test classes that carry it with the same {@code restClient()} value still share a single Quarkus application
 * instance between them (no restart in between).
 * <p>
 * Since Quarkus 4.1 (see <a href="https://github.com/quarkusio/quarkus/pull/58225">quarkusio/quarkus#58225</a>), Quarkus
 * discovers meta-annotations like this one anywhere in the test source tree, not only on the running test's own
 * class hierarchy &mdash; but a restricted scope such as this one is only ever honored <em>inside</em> that
 * hierarchy, so placing {@code @ConnectWireMock} on an unrelated holder or base class elsewhere in the module has no
 * effect on classes outside its own hierarchy. This matches the behavior {@code @ConnectWireMock} has always had, on
 * every Quarkus version, including before 4.1.
 * <p>
 * If instead you want a single holder class, anywhere in the test source tree, to activate WireMock for the
 * <strong>whole module</strong> &mdash; the common "register it once" pattern &mdash; use {@link ConnectWireMockGlobal}
 * instead:
 *
 * <pre>
 * &#64;ConnectWireMockGlobal
 * class WithWireMock {
 * }
 * </pre>
 * <p>
 * Mixing {@code @ConnectWireMock} and {@code @ConnectWireMockGlobal} in the same module is possible, but will very
 * likely be confusing: most projects should pick one and use it consistently.
 */
@WithTestResource(value = WireMockServerConnector.class, scope = TestResourceScope.MATCHING_RESOURCES)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Repeatable(ConnectWireMock.List.class)
public @interface ConnectWireMock {

    /**
     * Name of a configured REST client (as used in the {@code quarkus.rest-client.<name>.url} property) whose base
     * URL should automatically be redirected to the WireMock {@code Dev Service}.
     * <p>
     * Left empty by default, since an application can have multiple REST clients and only some of them may need to
     * be redirected to WireMock for a given test. Repeat {@code @ConnectWireMock} to redirect more than one REST
     * client.
     * <p>
     * This is a single {@code String} rather than a {@code String[]} on purpose: Quarkus decides whether a test
     * resource's owning application context can be reused across test classes by comparing the reflected values of
     * this annotation's attributes, and array-typed attribute values never compare equal in that check (arrays
     * don't implement {@code equals()}), which would force an application restart between every test class carrying
     * this annotation.
     */
    String restClient() default "";

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @WithTestResourceRepeatable(ConnectWireMock.class)
    @interface List {
        ConnectWireMock[] value();
    }
}
