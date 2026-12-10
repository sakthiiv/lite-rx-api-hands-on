package io.pivotal.literx;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

/**
 * Cold publishers restart from scratch for each subscriber (default).
 * Hot publishers multicast a single live sequence to all subscribers.
 */
public class Part13HotCold {

//========================================================================================

	// TODO Make `cold` hot: subscribers share the same run. Late subscribers miss what was already emitted.
	//      Hint: .share()
	Flux<Integer> makeHot(Flux<Integer> cold) {
		return null;
	}

//========================================================================================

	// TODO Make `cold` hot AND replay the entire history to late subscribers.
	//      Hint: .cache()
	Flux<Integer> cacheAll(Flux<Integer> cold) {
		return null;
	}

//========================================================================================

	// TODO Cache a Mono so its source is only computed ONCE, even when subscribed multiple times.
	//      Hint: .cache()
	Mono<Integer> cacheMonoOnce(Mono<Integer> expensive) {
		return null;
	}

//========================================================================================

	// TODO Return a Sinks.Many that multicasts to all current subscribers,
	//      with an in-memory backpressure buffer. Caller will emit via tryEmitNext().
	//      Hint: Sinks.many().multicast().onBackpressureBuffer()
	Sinks.Many<Integer> createMulticastSink() {
		return null;
	}

}
