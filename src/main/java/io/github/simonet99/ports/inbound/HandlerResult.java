/*
 * Copyright 2026 Simone Tomada
 * Developed privately for educational purposes.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.simonet99.ports.inbound;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Outcome of a handler: either {@link Ok} with an output or {@link Err} with an expected failure.
 * <p>
 * The output type {@code R} is unconstrained (DTOs, lists, {@code Optional}, {@code Void}...).
 * The error type {@code E} must be a {@link HandlerError}, typically a sealed hierarchy owned by the feature.
 * <p>
 * Intended usage:
 * <ul>
 *   <li><b>Features</b> build results with {@link #ok(Object)} and {@link #err(HandlerError)}
 *       and return early on failure. They should not need to inspect a result.</li>
 * </ul>
 * Unexpected failures (infrastructure, bugs) are never wrapped in a result; they are thrown.
 * <p>
 * All type inspection ({@code instanceof}) is confined to this interface, so that no other code has to
 * perform it.
 *
 * @param <R> the output type carried by {@link Ok}
 * @param <E> the expected-failure type carried by {@link Err}
 */
public sealed interface HandlerResult<R, E extends HandlerError> permits HandlerResult.Ok, HandlerResult.Err {

    /**
     * Successful outcome.
     *
     * @param value the handler output; may be {@code null} (e.g. for commands with no output)
     */
    record Ok<R, E extends HandlerError>(R value) implements HandlerResult<R, E> {
    }

    /**
     * Expected business failure.
     *
     * @param error the failure; never {@code null}
     */
    record Err<R, E extends HandlerError>(E error) implements HandlerResult<R, E> {
        public Err {
            Objects.requireNonNull(error, "error");
        }
    }

    /**
     * Creates a successful result. Use it in a handler when the operation completed.
     *
     * @param value the output, or {@code null} if there is none
     */
    static <R, E extends HandlerError> HandlerResult<R, E> ok(R value) {
        return new Ok<>(value);
    }

    /**
     * Creates a failed result. Use it in a handler for an <i>expected</i> business failure
     * (validation, not found, conflict...). For unexpected failures throw an exception instead.
     *
     * @param error the failure; must not be {@code null}
     * @throws NullPointerException if {@code error} is {@code null}
     */
    static <R, E extends HandlerError> HandlerResult<R, E> err(E error) {
        return new Err<>(error);
    }

    /**
     * Tells whether this result is an {@link Ok}. Prefer {@link #fold} to branch on the outcome;
     * this is meant for simple checks such as assertions in tests.
     */
    default boolean isOk() {
        return this instanceof Ok;
    }

    /**
     * Tells whether this result is an {@link Err}. Prefer {@link #fold} to branch on the outcome;
     * this is meant for simple checks such as assertions in tests.
     */
    default boolean isErr() {
        return this instanceof Err;
    }

     /**
     * Collapses this result into a single value: applies {@code onOk} to the output or {@code onErr}
     * to the error. This is the way for callers (controllers, tests) to inspect a result.
     */
    default <T> T fold(Function<? super R, ? extends T> onOk, Function<? super E, ? extends T> onErr) {
        Objects.requireNonNull(onOk, "onOk");
        Objects.requireNonNull(onErr, "onErr");
        if (this instanceof Ok<R, E> ok) {
            return onOk.apply(ok.value());
        }
        return onErr.apply(((Err<R, E>) this).error());
    }

    /**
     * Manual access to the output: present only if this is an {@link Ok}.
     * Named differently from the {@code value()} accessor of {@link Ok}, which is not on this interface.
     */
    default Optional<R> getValue() {
        return this instanceof Ok<R, E> ok ? Optional.of(ok.value()) : Optional.empty();
    }

    /**
     * Manual access to the error: present only if this is an {@link Err}.
     */
    default Optional<E> getError() {
        return this instanceof Err<R, E> err ? Optional.of(err.error()) : Optional.empty();
    }
}
