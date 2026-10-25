/*
 * Copyright 2026 Simone Tomada
 * Developed privately for the betterment of software engineering.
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
