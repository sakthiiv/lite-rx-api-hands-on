# Part14Context

Per-subscription key/value store. Reactor's answer to thread-local when you can't rely on threads (because reactive hops them).

Source: `src/main/java/io/pivotal/literx/Part14Context.java`.

## The counter-intuitive flow direction

Context flows **from the subscriber UP the chain to the source**. You write it **close to the subscriber** and read it **anywhere above**.

```
source                ← reads context (deferContextual)
  .map(...)
  .flatMap(...)
  .contextWrite(...)  ← writes context
subscribe();
```

If you write the context *above* the read, nothing sees it. That's the #1 context bug.

## `prefixWithUserFromContext` → `Mono.deferContextual(...)`

Read the context at subscription time.

```java
return source.flatMap(v ->
    Mono.deferContextual(ctx -> Mono.just(ctx.get("user") + ":" + v))
);
```

`ctx.get(key)` throws if the key is missing — use `getOrDefault` if that's not safe.

## `provideUser` → `.contextWrite(Context.of(...))`

Put a key into the context visible to everything upstream.

```java
return source.contextWrite(Context.of("user", userId));
```

Also available: `.contextWrite(ctx -> ctx.put(key, value))` for composing with existing context.

## `readUserWithDefault` → `ctx.getOrDefault(key, fallback)`

Safer read when the key may not be present.

```java
return source.flatMap(v ->
    Mono.deferContextual(ctx -> Mono.just(ctx.getOrDefault("user", "anonymous") + ":" + v))
);
```

## `readMultipleKeys` — composing

```java
return source.flatMap(v ->
    Mono.deferContextual(ctx ->
        Mono.just(ctx.get("tenant") + "/" + ctx.get("user") + ":" + v))
);
```

## Common uses in real code

- **Request tracing** — propagate a correlation/trace id without passing it as a parameter through every method
- **Auth** — carry the authenticated principal through a pipeline
- **MDC logging** — bridge SLF4J MDC across reactive boundaries (there's a `MDCContext` pattern)
- **Tenant context** in multi-tenant apps

## Rules of thumb

- Always put `.contextWrite(...)` **below** (downstream of) the operators that need to read.
- Prefer `getOrDefault` over `get` in library code.
- Context is immutable — `contextWrite` layers a new view; it doesn't mutate what others see.
- Don't abuse it as a general argument-passing mechanism — it's for *cross-cutting* concerns.
