# Part02Mono

Creating `Mono` instances (0-or-1 emission). Source: `src/main/java/io/pivotal/literx/Part02Mono.java`.

## `emptyMono` → `Mono.empty()`

Completes immediately with no value. The idiomatic "not found" — **not** an error.

```java
return Mono.empty();
```

Returns `Mono<Object>`; use `Mono.<String>empty()` if inference struggles.

## `monoWithNoSignal` → `Mono.never()`

Emits nothing, ever — no value, no completion, no error. Used for testing timeout behavior or as a pause in composition.

```java
return Mono.never();
```

The test asserts a `expectTimeout(...)` precisely because `never()` never terminates. `Mono.empty()` here would fail with "expected timeout, got onComplete".

## `fooMono` → `Mono.just(T)`

Single known value, eagerly captured.

```java
return Mono.just("foo");
```

**`Mono.just(null)` throws NPE at construction.** If the value might be null, use `Mono.justOrEmpty(value)` or `Mono.justOrEmpty(optional)`. For lazy/expensive computation, use `Mono.fromCallable(() -> ...)`.

## `errorMono` → `Mono.error(Throwable)`

Terminal error signal.

```java
return Mono.error(new IllegalStateException());
```

Same rule as `Flux.error`: don't `throw` from the method body. Use `Mono.error(() -> new ...())` for per-subscriber stack traces.
