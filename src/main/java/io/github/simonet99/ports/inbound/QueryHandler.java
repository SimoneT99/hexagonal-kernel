package io.github.simonet99.ports.inbound;

/** Inbound port for a {@link Query}. Same failure conventions as {@link CommandHandler}. */
@FunctionalInterface
public interface QueryHandler<Q extends Query, R, E extends HandlerError> {
    HandlerResult<R, E> handle(Q query);
}
