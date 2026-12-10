# Part15Backpressure

What happens when the producer emits faster than the consumer can take.

Source: `src/main/java/io/pivotal/literx/Part15Backpressure.java`.

## When does backpressure actually matter?

Only for **non-cooperative** or **hot** sources: `Flux.interval`, `Sinks`, user input, network events, timed producers. A cold `Flux.just(1, 2, 3)` honors `request(n)` natively — the "producer" never outruns the consumer.

The strategies below only *engage* when there's real overflow. The tests here only verify the operator is wired correctly; see the Reactor docs for overflow-simulation patterns.

## The four strategies

| Operator | Behaviour on overflow |
|---|---|
| `.onBackpressureBuffer()` | Keep everything in memory until consumer catches up |
| `.onBackpressureBuffer(size, onOverflow)` | Bounded buffer — overflow handler fires when full |
| `.onBackpressureDrop()` | Silently drop anything over demand |
| `.onBackpressureDrop(onDropped)` | Drop + callback (for logging/metrics) |
| `.onBackpressureLatest()` | Keep only the most recent; overwrite older pending items |
| `.onBackpressureError()` | Signal `IllegalStateException` on overflow (fail fast) |

## Choosing

- **Buffer** when every item matters and memory isn't a concern. Risk: unbounded growth → OOM.
- **Drop** when you want best-effort and loss is acceptable (metrics, telemetry).
- **Latest** when only the current state matters (UI updates, price tickers — old values are useless).
- **Error** when overflow represents a bug you want surfaced immediately in dev/CI.

## Solutions

```java
return source.onBackpressureBuffer();
return source.onBackpressureDrop();
return source.onBackpressureLatest();
return source.onBackpressureError();
```

## Related operators you'll meet soon

- `.limitRate(n)` — pre-fetch `n` at a time; useful when upstream isn't backpressure-aware
- `.sample(Duration)` — periodic sampling; natural fit for "latest" semantics
- `.buffer(n)` / `.window(n)` — reshape the stream into chunks instead of dropping

## Rules of thumb

- Default behavior if you don't apply any strategy and overflow happens: `OverflowException`. "Silent buffer forever" is NOT the default.
- Backpressure strategy sits **near the producer**, before the slow consumer. Downstream slowness propagates up.
- If you're on `Flux.just` or `Flux.fromIterable` and seeing overflow errors, the bug is upstream — something injected a non-cooperative source.
