package io.pivotal.literx;

import reactor.core.publisher.Flux;

/**
 * Backpressure strategies control what happens when the producer is faster than the consumer.
 * Only engage when there's actual overflow (unbounded hot sources, timed producers, etc.).
 * A cold `Flux.just(...)` already honors demand cooperatively and never overflows.
 */
public class Part15Backpressure {

//========================================================================================

	// TODO Buffer unlimited overflow in memory until the consumer catches up.
	//      Hint: .onBackpressureBuffer()
	Flux<Integer> bufferOverflow(Flux<Integer> source) {
		return null;
	}

//========================================================================================

	// TODO Drop any item the consumer can't take right now.
	//      Hint: .onBackpressureDrop()
	Flux<Integer> dropOverflow(Flux<Integer> source) {
		return null;
	}

//========================================================================================

	// TODO Keep only the most recent item when the consumer is slow (older ones overwritten).
	//      Hint: .onBackpressureLatest()
	Flux<Integer> keepLatest(Flux<Integer> source) {
		return null;
	}

//========================================================================================

	// TODO Fail the stream when overflow occurs.
	//      Hint: .onBackpressureError()
	Flux<Integer> errorOnOverflow(Flux<Integer> source) {
		return null;
	}

}
