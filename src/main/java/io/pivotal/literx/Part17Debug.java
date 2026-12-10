package io.pivotal.literx;

import reactor.core.publisher.Flux;

/**
 * Reactor stack traces are notoriously unhelpful — the real failure is at ASSEMBLY time
 * but you see it at SUBSCRIPTION time with a stack full of operator internals.
 * These operators annotate the chain so failures point at YOUR code.
 */
public class Part17Debug {

//========================================================================================

	// TODO Give the flux a human-readable name (visible in error messages, metrics, debug output).
	//      Hint: .name(String)
	Flux<Integer> withName(Flux<Integer> source, String name) {
		return null;
	}

//========================================================================================

	// TODO Add a (key, value) tag to the flux — like structured metadata on the operator chain.
	//      Hint: .tag(key, value)
	Flux<Integer> withTag(Flux<Integer> source, String key, String value) {
		return null;
	}

//========================================================================================

	// TODO Add a checkpoint with a description. When an error occurs downstream, the description
	//      is attached to the exception as a suppressed hint — pointing at THIS place in the chain.
	//      Use the forceStackTrace variant so the hint always includes the assembly site.
	//      Hint: .checkpoint(description, true)
	Flux<Integer> withCheckpoint(Flux<Integer> source, String description) {
		return null;
	}

//========================================================================================

	// TODO Log every Reactive Streams signal (onSubscribe, request, onNext, onComplete, onError, cancel)
	//      under the given category — useful for understanding what the pipeline is doing.
	//      Hint: .log(category)
	Flux<Integer> withLog(Flux<Integer> source, String category) {
		return null;
	}

}
