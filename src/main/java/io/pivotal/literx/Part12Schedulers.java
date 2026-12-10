package io.pivotal.literx;

import java.time.Duration;
import java.util.function.Function;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

/**
 * Learn how Reactor schedulers control where work runs:
 * - subscribeOn: affects the source (and everything upstream) — one per chain wins (the first one).
 * - publishOn: switches the thread for everything downstream — can be stacked.
 */
public class Part12Schedulers {

//========================================================================================

	// TODO Run the whole chain on the boundedElastic scheduler using subscribeOn.
	Mono<String> runOnBoundedElastic(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO Switch the thread for anything downstream of `source` onto the parallel scheduler
	//      using publishOn (operators the CALLER adds after this should run on parallel).
	Mono<String> publishDownstreamOnParallel(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO For each incoming integer, run `blockingWork` on the boundedElastic scheduler so it
	//      doesn't stall the subscriber thread. Use flatMap + Mono.fromCallable + subscribeOn.
	Flux<String> runBlockingPerItem(Flux<Integer> source, Function<Integer, String> blockingWork) {
		return null;
	}

//========================================================================================

	// TODO Delay `source` by `delay`, explicitly using the provided scheduler (not the default).
	Mono<String> delayUsingScheduler(Mono<String> source, Duration delay, Scheduler scheduler) {
		return null;
	}

}
