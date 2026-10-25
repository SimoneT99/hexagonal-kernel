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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HandlerResultTest {

    record TestError(String reason) implements HandlerError {
    }

    record OtherError(int code) implements HandlerError {
    }

    private static HandlerResult<Integer, TestError> ok(int v) {
        return HandlerResult.ok(v);
    }

    private static HandlerResult<Integer, TestError> err(String reason) {
        return HandlerResult.err(new TestError(reason));
    }

    @Test
    void mapTransformsOnlyOk() {
        assertEquals(ok(4), ok(2).map(v -> v * 2));
        assertEquals(err("boom"), err("boom").map(v -> v * 2));
    }

    @Test
    void mapErrorTransformsOnlyErr() {
        assertEquals(HandlerResult.err(new OtherError(4)),
                err("boom").mapError(e -> new OtherError(e.reason().length())));
        assertEquals(HandlerResult.ok(1), ok(1).mapError(e -> new OtherError(0)));
    }

    @Test
    void flatMapShortCircuitsOnErr() {
        assertTrue(err("boom").flatMap(v -> ok(v + 1)).isErr());
        assertEquals(ok(3), ok(2).flatMap(v -> ok(v + 1)));
    }

    @Test
    void foldCollapsesBothBranches() {
        assertEquals("ok:1", ok(1).fold(v -> "ok:" + v, e -> "err:" + e.reason()));
        assertEquals("err:x", err("x").fold(v -> "ok:" + v, e -> "err:" + e.reason()));
    }

    @Test
    void errRejectsNullError() {
        assertThrows(NullPointerException.class, () -> HandlerResult.err(null));
    }
}
