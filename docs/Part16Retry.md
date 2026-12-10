# Part16Retry

Retry, timeout, and fallback — the resilience primitives you'll reach for on day one of real reactive code.

Source: `src/main/java/io/pivotal/literx/Part16Retry.java`.

## `retryThreeTimes` → `.retry(long)`

Re-subscribe on any error, up to N times. **Total attempts = N + 1** (original + retries).

```java
return source.retry(3);
```

Dumb retry (no delay, no filtering) — fine for tests and one-off scripts. Hostile to downstream services in production. Prefer backoff.

## `retryWithBackoff` → `.retryWhen(Retry.backoff(n, d))`

Exponential backoff with jitter built in. Requires `import reactor.util.retry.Retry`.

```java
return source.retryWhen(Retry.backoff(3, Duration.ofMillis(10)));
```

Variants worth knowing:
- `Retry.fixedDelay(n, d)` — same delay every time
- `Retry.backoff(n, d).filter(ex -> ex instanceof TransientException)` — retry only certain errors
- `Retry.backoff(n, d).maxBackoff(Duration.ofSeconds(5))` — cap the delay growth
- `Retry.backoff(n, d).jitter(0.5)` — more jitter (default is 0.5)

## `timeoutAfter` → `.timeout(Duration)`

Signal `TimeoutException` if the source doesn't emit within the duration.

```java
return source.timeout(timeout);
```

On a `Mono`, "emit" means produce the single value or complete empty. On a `Flux`, each inter-item gap gets its own timeout.

## `timeoutWithFallback` → `.timeout(d).onErrorReturn(fallback)`

Combine timeout with a safe default. `onErrorReturn` catches any error (including `TimeoutException`) and swaps in the fallback value.

```java
return source.timeout(timeout).onErrorReturn(fallback);
```

More targeted alternatives:
- `.timeout(d, Mono.just(fallback))` — fallback **only on timeout**, not other errors
- `.onErrorReturn(TimeoutException.class, fallback)` — fallback only for that exception type

## `defaultOnEmpty` → `.defaultIfEmpty(T)`

Replace empty completion with a value. Does **not** catch errors — only "empty success".

```java
return source.defaultIfEmpty(fallback);
```

Related:
- `.switchIfEmpty(Mono<T>)` — switch to another publisher instead of a static value

## Composition pattern

```java
source
    .timeout(Duration.ofSeconds(2))
    .retryWhen(Retry.backoff(3, Duration.ofMillis(100))
        .filter(ex -> !(ex instanceof MyFatalException)))
    .onErrorReturn(FALLBACK);
```

Reads as: "fail fast after 2s, retry transient errors up to 3 times with backoff, then give up and return a fallback."

## Rules of thumb

- Order matters: `.timeout().retry()` retries on timeout; `.retry().timeout()` caps total time.
- Always filter what you retry — never retry a 400 Bad Request or auth failure, only transient errors.
- `.retry(n)` is the beginner version. `.retryWhen(Retry.backoff(...))` is what you ship.
- `.onErrorReturn` eats errors silently — log or `.doOnError(...)` first so the failure isn't invisible.
