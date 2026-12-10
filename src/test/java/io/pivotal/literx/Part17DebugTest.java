package io.pivotal.literx;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

public class Part17DebugTest {

	Part17Debug workshop = new Part17Debug();

	PrintStream originalConsole = System.out;
	ByteArrayOutputStream logConsole;

	@AfterEach
	public void afterEach() {
		if (logConsole != null) {
			originalConsole.println(logConsole.toString());
			System.setOut(originalConsole);
			logConsole = null;
		}
	}

//========================================================================================

	@Test
	public void namePreservesStream() {
		StepVerifier.create(workshop.withName(Flux.just(1, 2, 3), "my-pipeline"))
				.expectNext(1, 2, 3)
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void tagPreservesStream() {
		StepVerifier.create(workshop.withTag(Flux.just(1, 2, 3), "stage", "transform"))
				.expectNext(1, 2, 3)
				.verifyComplete();
	}

//========================================================================================

	@Test
	public void checkpointDescriptionAppearsInErrorTrace() {
		Flux<Integer> withCp = workshop.withCheckpoint(
				Flux.<Integer>error(new RuntimeException("boom")),
				"at-my-checkpoint"
		);

		StepVerifier.create(withCp)
				.verifyErrorSatisfies(err -> {
					// Reactor attaches checkpoint info as suppressed exceptions
					boolean hasHint = err.getSuppressed().length > 0
							&& java.util.Arrays.stream(err.getSuppressed())
								.anyMatch(s -> s.getMessage() != null && s.getMessage().contains("at-my-checkpoint"));
					assertThat(hasHint)
							.as("expected checkpoint description in suppressed exceptions")
							.isTrue();
				});
	}

//========================================================================================

	@Test
	public void logEmitsSignalsToStdout() {
		logConsole = new ByteArrayOutputStream();
		System.setOut(new PrintStream(logConsole));

		StepVerifier.create(workshop.withLog(Flux.just(1, 2), "test-category"))
				.expectNext(1, 2)
				.verifyComplete();

		String out = logConsole.toString();
		assertThat(out).contains("test-category");
		assertThat(out).contains("onNext(1)");
		assertThat(out).contains("onComplete()");
	}

}
