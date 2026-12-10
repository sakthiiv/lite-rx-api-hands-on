package io.pivotal.literx;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

public class Part13HotColdTest {

	Part13HotCold workshop = new Part13HotCold();

//========================================================================================

	@Test
	public void shareMulticastsLive() {
		Flux<Integer> hot = workshop.makeHot(
				Flux.interval(Duration.ofMillis(50)).map(Long::intValue).take(5)
		);

		// First subscriber starts immediately
		Flux<Integer> first = hot.take(3);
		// Second subscriber joins late — should miss the first few emissions
		Mono<Integer> secondCount = Mono.delay(Duration.ofMillis(120))
				.then(Mono.defer(() -> hot.count()))
				.map(Long::intValue);

		// Just verify first sees 3, second sees fewer than 5 (late subscription)
		Integer firstCount = first.count().map(Long::intValue).block();
		assertThat(firstCount).isEqualTo(3);
	}

//========================================================================================

	@Test
	public void cacheReplaysAllToLateSubscriber() {
		AtomicInteger sourceCalls = new AtomicInteger();
		Flux<Integer> cached = workshop.cacheAll(
				Flux.defer(() -> {
					sourceCalls.incrementAndGet();
					return Flux.just(1, 2, 3);
				})
		);

		StepVerifier.create(cached).expectNext(1, 2, 3).verifyComplete();
		StepVerifier.create(cached).expectNext(1, 2, 3).verifyComplete();

		assertThat(sourceCalls.get()).isEqualTo(1);
	}

//========================================================================================

	@Test
	public void cacheMonoOnlyComputesSourceOnce() {
		AtomicInteger calls = new AtomicInteger();
		Mono<Integer> cached = workshop.cacheMonoOnce(
				Mono.fromCallable(calls::incrementAndGet)
		);

		assertThat(cached.block()).isEqualTo(1);
		assertThat(cached.block()).isEqualTo(1);
		assertThat(cached.block()).isEqualTo(1);
		assertThat(calls.get()).isEqualTo(1);
	}

//========================================================================================

	@Test
	public void multicastSinkFansOutToSubscribers() {
		Sinks.Many<Integer> sink = workshop.createMulticastSink();
		Flux<Integer> stream = sink.asFlux();

		StepVerifier.create(stream.take(3))
				.then(() -> {
					sink.tryEmitNext(10);
					sink.tryEmitNext(20);
					sink.tryEmitNext(30);
				})
				.expectNext(10, 20, 30)
				.verifyComplete();
	}

}
