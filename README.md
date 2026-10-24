# hexagonal-kernel

This micro-library offers a template to implement a hexagonal (ports and adapters) layer, in
order to separate the core application domain from an external framework or infrastructure.

It consists of a set of interfaces that should be implemented in order to define the boundaries
of the system you are building, split into two packages:

- `inbound` — ports exposed by the core to the outside world: `Command`, `CommandHandler`,
  `Query`, `QueryHandler`, plus the shared `HandlerResult`/`HandlerError` error-handling types.
- `outbound` — ports the core depends on to reach external systems: `IDataLoader`, `IDataQuery`.

## Command handler
`CommandHandler` defines the inbound port for a command. Its purpose is to handle use cases that
cause a change in the system (a write operation). A `Command` is just a marker for the intent
being carried.

## Query handler
`QueryHandler` defines the inbound port for a query. Its purpose is to handle use cases that read
data from the system without changing it. A `Query` is just a marker for a read-only request.

## Data loader
`IDataLoader` is an outbound port and should not be used directly by the broader host
application; its purpose is to query data from external sources, typically from inside a
`QueryHandler` implementation.

The reason to keep it separate is that the core domain may work with heavy objects and a costly
query to populate them, so you may need a leaner, custom query that maps directly onto the data
source (e.g. the database), avoiding the heavier object construction and processing in the
application layer.

## Error handling
Handler outcomes are managed with a custom result-pattern implementation, `HandlerResult`
(`Ok`/`Err`), paired with the `HandlerError` marker interface:

- Expected business failures are returned as `HandlerResult.Err`, carrying a `HandlerError`
  implementation owned by the feature (typically a sealed hierarchy).
- Unexpected failures (infrastructure issues, bugs) are never wrapped in a result: they are
  thrown, so the host framework can roll back its transaction.

## Notes
Even though the separation is strict, there is no obligation on how to use these interfaces: a
command in a pure system should not return any value, but you can do it if you feel it's good
enough for your use case.

The main point of this architecture is to help bootstrap a cleanly separated and isolated
module/system/application, especially useful in legacy systems or across separated teams.

## Consuming this library

```xml
<dependency>
    <groupId>io.github.simonet99</groupId>
    <artifactId>hexagonal-kernel</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

While this artifact is a `SNAPSHOT`, consumers must build and `mvn install` this project locally
first so it is available in their local `~/.m2` repository.
