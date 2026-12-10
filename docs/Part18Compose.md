# Part18Compose

Package chunks of pipeline as reusable functions via `.transform()` / `.transformDeferred()`. The cleanest way to factor out cross-cutting concerns (logging, retry, metrics) without cluttering business code.

> **Not the same as [Part04Transform](../src/main/java/io/pivotal/literx/Part04Transform.java).** Part 04 teaches `map`/`flatMap` — transforming *values*. Part 18 is about `.transform()` the operator — reusing a chunk of *pipeline*. The naming collision is Reactor's own (`.transform()` was renamed from `.compose()` in 3.1); this part keeps "Compose" for clarity.

Source: `src/main/java/io/pivotal/literx/Part18Compose.java`.

## Why `.transform(fn)` is not just `.compose(fn)`

```java
flux.transform(f -> f.map(String::toUpperCase))
```

Equivalent to writing `f.map(String::toUpperCase)` inline — but now the operator chain is a **reusable** `Function<Flux<T>, Flux<R>>`.

```java
Function<Flux<User>, Flux<User>> withRetryAndLog = f -> f
    .log("user-service")
    .retryWhen(Retry.backoff(3, Duration.ofMillis(100)))
    .checkpoint("user-service");

userRepository.findAll().transform(withRetryAndLog);
orderRepository.findAll().transform(withRetryAndLog);
```

Same cross-cutting behavior in two places, defined once.

## `applyTransform` → `.transform(Function)`

```java
return source.transform(op);
```

The function runs **at assembly time** (once). All subscribers share the same resulting pipeline.

## `applyPrefixer` — authoring a reusable operator

```java
Function<Flux<String>, Flux<String>> prefixer = f -> f.map(v -> prefix + ":" + v);
return source.transform(prefixer);
```

Pattern: build the `Function`, then apply it via `.transform()`. The function is where your reusable logic lives.

## `applyDeferredCounter` → `.transformDeferred(Function)`

```java
return source.transformDeferred(f -> {
    java.util.concurrent.atomic.AtomicInteger counter = new java.util.concurrent.atomic.AtomicInteger();
    return f.map(v -> counter.incrementAndGet() + ":" + v);
});
```

The function runs **per subscription**, so each subscriber gets fresh state. Use this whenever the operator chain holds subscription-scoped state (counters, buffers, flags).

Rule of thumb: if the function closes over mutable state, use `transformDeferred`. Otherwise `transform` is fine and slightly cheaper.

## `.as(Function)` — the sibling for type-changing transforms

```java
flux.as(Flux::collectList);       // Flux<T> -> Mono<List<T>>
flux.as(f -> MyClient.sendAll(f)); // Flux<T> -> whatever
```

Same reusability idea, but unconstrained on return type (not just `Flux<R>`).

## Rules of thumb

- Prefer `.transform()` over copy-pasting operator chains. Your future self thanks you.
- Use `.transformDeferred()` when the operator holds per-subscriber state.
- Name the function — `Function<Flux<User>, Flux<User>> withRetry = ...` reads better than an inline lambda.
- `.as()` for type-changing one-shots that don't need to be reused.
