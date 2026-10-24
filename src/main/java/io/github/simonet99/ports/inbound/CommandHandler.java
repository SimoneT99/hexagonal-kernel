package io.github.simonet99.ports.inbound;

/**
 * Inbound port for a {@link Command}.
 * <p>
 * Expected business failures are returned as {@link HandlerResult.Err}; unexpected failures are thrown
 * so that the host framework can roll back its transaction.
 */
@FunctionalInterface
public interface CommandHandler<C extends Command, R, E extends HandlerError> {

    HandlerResult<R, E> handle(C command);
}
