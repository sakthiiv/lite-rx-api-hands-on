package io.pivotal.literx;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

public class Part12SchedulersTest {

	Part12Schedulers workshop = new Part12Schedulers();

//========================================================================================

	@Test
	public void subscribeOnMovesSource() {
		Mono<String> source = Mono.fromCallable(() -> Thread.currentThread().getName());

		StepVerifier.create(workshop.runOnBoundedElastic(source))
				.assertNext(name -> assertThat(name).startsWith("boundedElastic-"))
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void publishOnMovesDownstream() {
		Mono<String> source = Mono.just("start");

		Mono<String> observed = workshop.publishDownstreamOnParallel(source)
				.map(v -> v + "@" + Thread.currentThread().getName());

		StepVerifier.create(observed)
				.assertNext(v -> assertThat(v).contains("@parallel-"))
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void flatMapPlusSubscribeOnParallelizesBlockingWork() {
		List<String> results = workshop.runBlockingPerItem(
				Flux.just(1, 2, 3, 4),
				i -> Thread.currentThread().getName() + ":" + i
		).collectList().block();

		assertThat(results).hasSize(4);
		assertThat(results).allMatch(s -> s.contains("boundedElastic-"));
	}

//========================================================================================

	@Test
	public void delayWithExplicitScheduler() {
		StepVerifier.create(workshop.delayUsingScheduler(
						Mono.just("hi"),
						Duration.ofMillis(50),
						Schedulers.boundedElastic()))
				.expectNext("hi")
				.verifyComplete();
	}

}
