package io.pivotal.literx;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

public class Part15BackpressureTest {

	Part15Backpressure workshop = new Part15Backpressure();

//========================================================================================

	@Test
	public void bufferPassesEverythingThrough() {
		StepVerifier.create(workshop.bufferOverflow(Flux.range(1, 5)))
				.expectNext(1, 2, 3, 4, 5)
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void dropPassesWhenConsumerKeepsUp() {
		// With a cold cooperative source, nothing is dropped.
		StepVerifier.create(workshop.dropOverflow(Flux.range(1, 5)))
				.expectNext(1, 2, 3, 4, 5)
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void keepLatestPassesWhenConsumerKeepsUp() {
		StepVerifier.create(workshop.keepLatest(Flux.range(1, 5)))
				.expectNext(1, 2, 3, 4, 5)
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void errorStrategyDoesNotFireUnderCooperativeDemand() {
		StepVerifier.create(workshop.errorOnOverflow(Flux.range(1, 5)))
				.expectNext(1, 2, 3, 4, 5)
				.verifyComplete();
	}

}
