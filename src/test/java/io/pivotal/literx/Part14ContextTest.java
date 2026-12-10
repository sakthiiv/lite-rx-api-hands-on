package io.pivotal.literx;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.util.context.Context;

public class Part14ContextTest {

	Part14Context workshop = new Part14Context();

//========================================================================================

	@Test
	public void readsContextKey() {
		Mono<String> mono = workshop.prefixWithUserFromContext(Mono.just("hello"))
				.contextWrite(Context.of("user", "alice"));

		StepVerifier.create(mono)
				.expectNext("alice:hello")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void writesContextForUpstream() {
		// provideUser writes the context; prefixWithUserFromContext (applied earlier in the chain,
		// upstream) will see it at subscription time.
		Mono<String> composed = workshop.provideUser(
				workshop.prefixWithUserFromContext(Mono.just("hi")),
				"bob"
		);

		StepVerifier.create(composed)
				.expectNext("bob:hi")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void defaultsWhenKeyMissing() {
		StepVerifier.create(workshop.readUserWithDefault(Mono.just("hi")))
				.expectNext("anonymous:hi")
				.verifyComplete();
	}

	@Test
	public void usesProvidedValueWhenKeyPresent() {
		Mono<String> mono = workshop.readUserWithDefault(Mono.just("hi"))
				.contextWrite(Context.of("user", "alice"));

		StepVerifier.create(mono)
				.expectNext("alice:hi")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void readsMultipleKeys() {
		Mono<String> mono = workshop.readMultipleKeys(Mono.just("hi"))
				.contextWrite(Context.of("user", "alice", "tenant", "acme"));

		StepVerifier.create(mono)
				.expectNext("acme/alice:hi")
				.verifyComplete();
	}

}
