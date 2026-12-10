# Part13HotCold

**Cold** = each subscriber gets its own run of the source. **Hot** = one live run, multicast to all. Default is cold.

Source: `src/main/java/io/pivotal/literx/Part13HotCold.java`.

## Why this matters

```java
Flux<Integer> f = Flux.defer(() -> {
    System.out.println("fetching");
    return Flux.just(1, 2, 3);
});
f.subscribe(...);  // prints "fetching"
f.subscribe(...);  // prints "fetching" AGAIN
```

Cold is usually what you want (idempotent, each consumer independent). But when the source is **expensive, live, or non-repeatable**, you need hot.

## `makeHot` → `.share()`

Multicasts a live sequence. The *first* subscriber triggers the upstream subscription; subsequent subscribers join in progress and **miss past emissions**.

```java
return cold.share();
```

Think: news broadcast. Tune in at 9:05, you don't hear the 9:00 segment.

## `cacheAll` → `.cache()`

Multicasts AND replays the entire history to late subscribers. Also makes the upstream run exactly once.

```java
return cold.cache();
```

Variants:
- `.cache(int history)` — replay only the last N items
- `.cache(Duration ttl)` — expire cached entries after a time window

## `cacheMonoOnce` → `Mono.cache()`

The Mono equivalent — turns an expensive single-value source into a memoized one.

```java
return expensive.cache();
```

Classic use: cache the result of an auth-token fetch so you don't hit the identity server on every downstream call.

## `createMulticastSink` → `Sinks.many().multicast().onBackpressureBuffer()`

A programmatic hot source. Useful for bridging imperative event sources (callbacks, listeners, UI events) into Reactor.

```java
return Sinks.many().multicast().onBackpressureBuffer();
```

Emit via `sink.tryEmitNext(value)` / `sink.tryEmitComplete()` / `sink.tryEmitError(e)`. Consume via `sink.asFlux()`.

Variants — pick deliberately:
- `.multicast()` — fan out to N current subscribers; late ones miss past
- `.replay().all()` — like `.cache()`, late subscribers get history
- `.unicast()` — exactly one subscriber allowed

## Rules of thumb

- Default to cold. Reach for hot only when "replay from scratch" is wrong semantically or too expensive.
- `.share()` + no subscribers = no upstream subscription. Hot doesn't mean "always running" — it means "one run, shared when subscribed."
- `Sinks` return a `Sinks.EmitResult` from `tryEmit*` — check it in production code. Silent drops are a common bug.
