package io.github.simonet99.ports.inbound;

/**
 * Marker for an expected business failure returned by a handler.
 * Each feature should model its errors as a sealed hierarchy implementing this interface.
 * Unexpected failures are not errors: they are thrown.
 */
public interface HandlerError {
}
