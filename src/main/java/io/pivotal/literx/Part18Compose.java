package io.pivotal.literx;

import java.util.function.Function;

import reactor.core.publisher.Flux;

/**
 * .transform() and .transformDeferred() let you package a chunk of pipeline
 * as a reusable Function<Flux<T>, Flux<R>>. Essential for keeping cross-cutting
 * concerns (logging, retry, metrics) out of your business pipelines.
 */
public class Part18Compose {

//========================================================================================

	// TODO Apply the given operator function to the source.
	//      Hint: .transform(Function)
	Flux<String> applyTransform(Flux<String> source, Function<Flux<String>, Flux<String>> op) {
		return null;
	}

//========================================================================================

	// TODO Build the pipeline [prefixer] ONCE, then apply it to `source` via transform.
	//      The prefixer should map each String to "{prefix}:{value}". Package it as a Function.
	Flux<String> applyPrefixer(Flux<String> source, String prefix) {
		return null;
	}

//========================================================================================

	// TODO Apply the operator PER SUBSCRIBER (not once at assembly) so each subscription
	//      gets its own state. Use transformDeferred.
	//      The operator function should maintain a per-subscriber counter and prepend it: "1:a", "2:b", "3:c".
	//      Hint: transformDeferred(Function) — Function is invoked on each subscribe.
	Flux<String> applyDeferredCounter(Flux<String> source) {
		return null;
	}

}
