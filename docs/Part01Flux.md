# Part01Flux

Creating `Flux` instances. Source: `src/main/java/io/pivotal/literx/Part01Flux.java`.

## `emptyFlux` → `Flux.empty()`

Completes immediately with no values.

```java
return Flux.empty();
```

**Not** `Flux.never()` — that never completes and will hang any test.

## `fooBarFluxFromValues` → `Flux.just(T...)`

Varargs factory for a short, known sequence.

```java
return Flux.just("foo", "bar");
```

`Flux.just(someArray)` would emit the array as **one** item — use `fromArray` for that.

## `fooBarFluxFromList` → `Flux.fromIterable(Iterable)`

Adapts any collection into a Flux.

```java
return Flux.fromIterable(Arrays.asList("foo", "bar"));
```

Siblings: `fromArray(T[])`, `fromStream(Stream)`. `fromStream` with a bare `Stream` is **single-subscribe** — use the `Supplier<Stream>` overload if re-subscription matters.

## `errorFlux` → `Flux.error(Throwable)`

Produces a Flux that terminates with that error signal.

```java
return Flux.error(new IllegalStateException());
```

Do **not** `throw` from the method body — that fails the caller, not the subscriber. Errors in Reactor are terminal signals, not thrown exceptions. For per-subscriber stack traces use `Flux.error(() -> new IllegalStateException())`.

## `counter` → `Flux.interval(Duration).take(n)`

Time-based cold producer, bounded with `take`.

```java
return Flux.interval(Duration.ofMillis(100)).take(10);
```

`interval` is **infinite by default** and runs on `Schedulers.parallel()`. Emits `Long`, starts at `0`. Forget `take` and you hang.
