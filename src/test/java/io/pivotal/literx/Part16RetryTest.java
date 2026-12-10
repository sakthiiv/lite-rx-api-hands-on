package io.pivotal.literx;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

public class Part16RetryTest {

	Part16Retry workshop = new Part16Retry();

//========================================================================================

	@Test
	public void retriesThreeTimes() {
		AtomicInteger calls = new AtomicInteger();
		Mono<String> flaky = Mono.defer(() -> {
			calls.incrementAndGet();
			return Mono.error(new RuntimeException("nope"));
		});

		StepVerifier.create(workshop.retryThreeTimes(flaky))
				.verifyError(RuntimeException.class);

		// Original attempt + 3 retries
		assertThat(calls.get()).isEqualTo(4);
	}

	@Test
	public void retryStopsOnceSucceeds() {
		AtomicInteger calls = new AtomicInteger();
		Mono<String> eventuallySucceeds = Mono.defer(() ->
				calls.incrementAndGet() < 3
						? Mono.error(new RuntimeException("try again"))
						: Mono.just("ok")
		);

		StepVerifier.create(workshop.retryThreeTimes(eventuallySucceeds))
				.expectNext("ok")
				.verifyComplete();

		assertThat(calls.get()).isEqualTo(3);
	}

//========================================================================================

	@Test
	public void retriesWithBackoffEventuallySucceeds() {
		AtomicInteger calls = new AtomicInteger();
		Mono<String> eventuallySucceeds = Mono.defer(() ->
				calls.incrementAndGet() < 3
						? Mono.error(new RuntimeException("try again"))
						: Mono.just("ok")
		);

		StepVerifier.create(workshop.retryWithBackoff(eventuallySucceeds))
				.expectNext("ok")
				.verifyComplete();

		assertThat(calls.get()).isEqualTo(3);
	}

//========================================================================================

	@Test
	public void timesOutWhenSourceTooSlow() {
		Mono<String> slow = Mono.just("late").delayElement(Duration.ofSeconds(1));

		StepVerifier.create(workshop.timeoutAfter(slow, Duration.ofMillis(50)))
				.verifyError(TimeoutException.class);
	}

	@Test
	public void timeoutPassesFastValueThrough() {
		StepVerifier.create(workshop.timeoutAfter(Mono.just("fast"), Duration.ofSeconds(1)))
				.expectNext("fast")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void timeoutFallsBackToFallbackValue() {
		Mono<String> slow = Mono.just("late").delayElement(Duration.ofSeconds(1));

		StepVerifier.create(workshop.timeoutWithFallback(slow, Duration.ofMillis(50), "default"))
				.expectNext("default")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void defaultOnEmptyFiresWhenSourceEmpty() {
		StepVerifier.create(workshop.defaultOnEmpty(Mono.empty(), "fallback"))
				.expectNext("fallback")
				.verifyComplete();
	}

	@Test
	public void defaultOnEmptyIgnoredWhenSourceHasValue() {
		StepVerifier.create(workshop.defaultOnEmpty(Mono.just("real"), "fallback"))
				.expectNext("real")
				.verifyComplete();
	}

}
