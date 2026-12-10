package io.pivotal.literx;

import reactor.core.publisher.Mono;
import reactor.util.context.Context;

/**
 * Reactor Context is a per-subscription key/value store. It flows from
 * the subscriber UP through the operator chain to the source — so you
 * `contextWrite` NEAR the subscriber, and `deferContextual` to READ it
 * further upstream.
 *
 * Think of it as thread-local, but tied to the subscription instead of the thread.
 */
public class Part14Context {

//========================================================================================

	// TODO Prepend the value of context key "user" to the mono's value.
	//      Use Mono.deferContextual to read the context at subscription time.
	Mono<String> prefixWithUserFromContext(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO Put the key "user" = userId into the context so upstream operators can read it.
	//      Use .contextWrite(...).
	Mono<String> provideUser(Mono<String> source, String userId) {
		return null;
	}

//========================================================================================

	// TODO Read "user" from context, falling back to "anonymous" when the key is absent.
	//      Prepend it to the mono's value.
	Mono<String> readUserWithDefault(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO Compose: read "user" and "tenant" from context and return "{tenant}/{user}:{value}".
	Mono<String> readMultipleKeys(Mono<String> source) {
		return null;
	}

}
