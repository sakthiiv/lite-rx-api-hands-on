package io.pivotal.literx;

import java.util.function.Function;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

public class Part18ComposeTest {

	Part18Compose workshop = new Part18Compose();

//========================================================================================

	@Test
	public void appliesTransformFunction() {
		Function<Flux<String>, Flux<String>> op =
				f -> f.map(String::toUpperCase);

		StepVerifier.create(workshop.applyTransform(Flux.just("a", "b"), op))
				.expectNext("A", "B")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void prefixerWorks() {
		StepVerifier.create(workshop.applyPrefixer(Flux.just("hi", "bye"), "say"))
				.expectNext("say:hi", "say:bye")
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void deferredCounterResetsPerSubscription() {
		Flux<String> stream = workshop.applyDeferredCounter(Flux.just("a", "b", "c"));

		// Each subscribe gets its own counter starting at 1
		StepVerifier.create(stream)
				.expectNext("1:a", "2:b", "3:c")
				.verifyComplete();

		StepVerifier.create(stream)
				.expectNext("1:a", "2:b", "3:c")
				.verifyComplete();
	}

}
