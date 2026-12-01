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
 * Same as {@link ConnectWireMock}, except it activates the WireMock {@code Dev Service} for the
 * <strong>whole test module</strong> rather than only for the class(es) that carry it.
 * <p>
 * Use this on a single, plain holder class anywhere in the test source tree &mdash; one that no test necessarily
 * extends &mdash; to register WireMock once for every test in the module:
 *
 * <pre>
 * &#64;ConnectWireMockGlobal
 * class WithWireMock {
 * }
 * </pre>
 * <p>
 * This relies on Quarkus discovering {@code GLOBAL}-scoped meta-annotations anywhere in the test source tree, not
 * only on the running test's own class hierarchy (see
 * <a href="https://github.com/quarkusio/quarkus/pull/58225">quarkusio/quarkus#58225</a>). Internally this carries
 * {@link TestResourceScope#GLOBAL}.
 * <p>
 * <strong>Requires Quarkus 4.1 or later.</strong> On an earlier Quarkus version, placing this annotation on a holder
 * class outside a test's own class hierarchy is silently ignored &mdash; no error, no WireMock, nothing injected
 * &mdash; because that Quarkus version does not discover it there at all. On such a version, place
 * {@link ConnectWireMock} directly on your test classes (or a base class they extend) instead.
 * <p>
 * If instead you want {@code @ConnectWireMockGlobal}'s effects &mdash; in particular a {@code restClient()} redirect
 * &mdash; limited to the class(es) that actually carry the annotation, use {@link ConnectWireMock} instead. Mixing
 * the two in the same module is possible, but will very likely be confusing: most projects should pick one and use
 * it consistently.
 */
@WithTestResource(value = WireMockServerConnectorGlobal.class, scope = TestResourceScope.GLOBAL)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Repeatable(ConnectWireMockGlobal.List.class)
public @interface ConnectWireMockGlobal {

    /**
     * Same as {@link ConnectWireMock#restClient()}.
     */
    String restClient() default "";

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @WithTestResourceRepeatable(ConnectWireMockGlobal.class)
    @interface List {
        ConnectWireMockGlobal[] value();
    }
}
