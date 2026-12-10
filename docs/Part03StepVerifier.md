# Part03StepVerifier

Testing reactive publishers. Source: `src/main/java/io/pivotal/literx/Part03StepVerifier.java`.

## The shape

```java
StepVerifier.create(publisher)   // 1. wrap (lazy)
    .expect...()                 // 2. script expectations
    .verifyComplete();           // 3. terminal — triggers subscription
```

**A chain without a terminal `verify*()` silently passes.** It asserted nothing.

## `expectFooBarComplete` — values then complete

```java
StepVerifier.create(flux)
    .expectNext("foo", "bar")
    .verifyComplete();
```

`expectNext` is varargs. `verifyComplete()` = `.expectComplete().verify()`.

## `expectFooBarError` — values then error

```java
StepVerifier.create(flux)
    .expectNext("foo", "bar")
    .verifyError(RuntimeException.class);
```

Strictness ladder for errors:
- `expectError()` — any error
- `expectError(Class)` — type (and subclasses)
- `expectErrorMessage(String)` — exact message
- `expectErrorSatisfies(Consumer)` — AssertJ-style assertions, **best failure messages**
- `expectErrorMatches(Predicate)` — boolean; poor failure messages

## `expectSkylerJesseComplete` — custom per-item assertion

The test emits `new User("swhite", null, null)` — `.equals()` would NPE on the null fields. You must assert only on `username`.

```java
StepVerifier.create(flux)
    .assertNext(u -> assertThat(u.getUsername()).isEqualTo("swhite"))
    .assertNext(u -> assertThat(u.getUsername()).isEqualTo("jpinkman"))
    .verifyComplete();
```

Prefer `assertNext(Consumer)` over `expectNextMatches(Predicate)` — AssertJ gives real diffs on failure; a boolean just says "predicate failed".

## `expect10Elements` — count only

```java
StepVerifier.create(flux)
    .expectNextCount(10)
    .verifyComplete();
```

Takes ~10 real seconds because `verify()` blocks until the publisher terminates. `verify()` returns the `Duration` taken. This real-time pain is the reason virtual time exists.

## `expect3600Elements` — virtual time

```java
StepVerifier.withVirtualTime(supplier)
    .expectSubscription()
    .thenAwait(Duration.ofHours(1))
    .expectNextCount(3600)
    .verifyComplete();
```

Takes a `Supplier<Flux>`, not a `Flux` — the supplier is invoked **after** `VirtualTimeScheduler` is installed, so `interval` picks it up. Always start the chain with `expectSubscription()`.

- `thenAwait(d)` — advance clock, don't care what happens
- `expectNoEvent(d)` — advance clock, **fail if anything was emitted** (use for debounce/quiet-window assertions)

Virtual time only drives schedulers that use the default `Schedulers.parallel()`. An explicit `.subscribeOn(Schedulers.boundedElastic())` escapes it.

## Cheat sheet

| Need | Operator |
|---|---|
| Specific value next | `expectNext(v)` / `expectNext(a, b, c)` |
| Count only | `expectNextCount(n)` |
| Custom assertion, good errors | `assertNext(Consumer)` |
| Custom predicate | `expectNextMatches(Predicate)` |
| Normal termination | `verifyComplete()` |
| Error termination | `verifyError(Class)` / `expectErrorSatisfies(...)` |
| Fast-forward time | `thenAwait(d)` |
| Assert silence | `expectNoEvent(d)` |
| Stop early | `.thenCancel().verify()` |
| **Actually run it** | any `.verify*()` call |
