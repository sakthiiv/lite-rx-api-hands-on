# Part17Debug

How to figure out what a reactive pipeline is actually doing. Reactor's default stack traces are notoriously unhelpful — these tools fix that.

Source: `src/main/java/io/pivotal/literx/Part17Debug.java`.

## The core problem

Reactor builds its operator chain at **assembly time** (when you write `.map(...).flatMap(...)`), but errors are signalled at **subscription time**, often on a different thread. The stack trace shows Reactor internals, not your code. These operators add breadcrumbs that survive that gap.

## `withName` → `.name(String)`

Attach a human-readable name to the pipeline. Shows up in Micrometer metrics, debug output, and (with `onOperatorDebug`) stack traces.

```java
return source.name(name);
```

Must be the **first** operator after assembly for metrics scope — subsequent operators inherit the name.

## `withTag` → `.tag(key, value)`

Structured metadata on the operator. Combined with `.name(...)`, this is how you label reactive pipelines for metrics.

```java
return source.tag(key, value);
```

Typical: `.name("user-lookup").tag("source", "cache")`.

## `withCheckpoint` → `.checkpoint(description, true)`

The most useful debugging operator. When something downstream fails, the checkpoint's description is attached to the exception as a **suppressed hint**, pointing a finger at this spot in the chain.

```java
return source.checkpoint(description, true);
```

Three forms:
- `.checkpoint()` — assembly-site stack only (cheap)
- `.checkpoint("description")` — description only (very cheap, no stack capture)
- `.checkpoint("description", true)` — description + forced stack trace (recommended for critical join points)

Add them at pipeline boundaries, around `flatMap` sections, before expensive external calls.

## `withLog` → `.log(category)`

Log every Reactive Streams signal: `onSubscribe`, `request(n)`, `onNext(x)`, `onComplete`, `onError`, `cancel`.

```java
return source.log(category);
```

Noisy. Use when you need to understand *exactly* what the pipeline is doing — request counts, cancellation, subscription timing. Remove before merge.

## Global: `Hooks.onOperatorDebug()`

```java
Hooks.onOperatorDebug();  // call ONCE at startup
```

Enables assembly-time stack-trace capture for **every** operator. Stack traces now point at your code. **Expensive** — don't leave it on in production. Keep it on in dev, enable in test by default, turn off in prod load tests.

Modern alternative: `reactor-tools` with `ReactorDebugAgent.init()` — same effect, much lower overhead, production-safe.

## Rules of thumb

- Default to `.checkpoint("description")` (no stack capture) at pipeline boundaries — cheap insurance.
- Pair `.name()` + `.tag()` for any reactive pipeline you expose metrics on.
- `.log()` is a dev tool, not a logging strategy. For structured logging use `.doOnNext`, `.doOnError` etc.
- In tests, enable `Hooks.onOperatorDebug()` in a `@BeforeAll` to get sane stack traces when things fail.
