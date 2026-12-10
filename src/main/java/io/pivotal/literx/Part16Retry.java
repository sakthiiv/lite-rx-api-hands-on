package io.pivotal.literx;

import java.time.Duration;

import reactor.core.publisher.Mono;

/**
 * Retry a failing source, bound total time with a timeout, and supply fallbacks.
 */
public class Part16Retry {

//========================================================================================

	// TODO Retry the source up to 3 times on any error (4 total attempts).
	//      Hint: .retry(long)
	Mono<String> retryThreeTimes(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO Retry with exponential backoff: up to 3 retries, starting 10ms apart.
	//      Hint: .retryWhen(Retry.backoff(maxAttempts, firstBackoff))
	Mono<String> retryWithBackoff(Mono<String> source) {
		return null;
	}

//========================================================================================

	// TODO Fail the mono with a TimeoutException if it doesn't emit within `timeout`.
	//      Hint: .timeout(Duration)
	Mono<String> timeoutAfter(Mono<String> source, Duration timeout) {
		return null;
	}

//========================================================================================

	// TODO If the source times out OR errors, fall back to the given value instead of failing.
	//      Hint: .timeout(d).onErrorReturn(fallback)
	Mono<String> timeoutWithFallback(Mono<String> source, Duration timeout, String fallback) {
		return null;
	}

//========================================================================================

	// TODO Return `fallback` if the source completes empty; otherwise the original value.
	//      Hint: .defaultIfEmpty(T)
	Mono<String> defaultOnEmpty(Mono<String> source, String fallback) {
		return null;
	}

}
