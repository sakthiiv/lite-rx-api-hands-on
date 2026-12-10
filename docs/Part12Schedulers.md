# Part12Schedulers

Where your reactive work actually runs. Source: `src/main/java/io/pivotal/literx/Part12Schedulers.java`.

## The two operators that matter

| Operator | Affects | Stackable? |
|---|---|---|
| `.subscribeOn(scheduler)` | the **source** and everything upstream of the first one | No — first one in the chain wins |
| `.publishOn(scheduler)` | everything **downstream** of this call | Yes — each switches thread again |

Pick `boundedElastic` for blocking I/O, `parallel` for CPU-bound non-blocking work, `single` for a dedicated worker, `immediate` to stay on the caller.

## `runOnBoundedElastic` → `.subscribeOn(Schedulers.boundedElastic())`

Moves the source off the subscriber thread.

```java
return source.subscribeOn(Schedulers.boundedElastic());
```

Only the **first** `subscribeOn` in a chain takes effect. Adding it later as a wrapper is fine; trying to override it isn't.

## `publishDownstreamOnParallel` → `.publishOn(Schedulers.parallel())`

Everything **after** this operator runs on `parallel`. Upstream is unchanged.

```java
return source.publishOn(Schedulers.parallel());
```

This is how you hand off from one scheduler to another mid-pipeline — e.g. do blocking I/O on `boundedElastic`, then switch to `parallel` for CPU work.

## `runBlockingPerItem` → `flatMap + subscribeOn` per item

The pattern for calling blocking code from a reactive pipeline.

```java
return source.flatMap(i ->
    Mono.fromCallable(() -> blockingWork.apply(i))
        .subscribeOn(Schedulers.boundedElastic())
);
```

Each item's blocking call lives on its own `boundedElastic` thread, so N items run concurrently. **Never** call blocking code inside a plain `.map` — it pins the subscriber thread.

## `delayUsingScheduler` → `.delayElement(d, scheduler)`

Many time-based operators have a scheduler overload. Use them when you need the delay to happen on a specific scheduler (for virtual-time testing, or to avoid loading `parallel`).

```java
return source.delayElement(delay, scheduler);
```

## Rules of thumb

- Default scheduler for `interval`/`delay`/retry-backoff is `Schedulers.parallel()`.
- **Don't block on `Schedulers.parallel()`** — it has very few threads. That's what `boundedElastic` is for.
- A single `.publishOn` near the end of your chain is enough for most "do everything upstream on scheduler X" needs.
- If a test asserts "runs on boundedElastic" but gets the caller's thread, you either missed the `subscribeOn` or put it before an operator that re-published.
