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


package io.github.simonet99.ports.outbound;

import java.util.List;

/// Data loader interface designed to help the definition of outbound ports for data reading operations.
///
/// Exceptions thrown by implementations must be treated by the caller as unexpected errors.
/// 
/// Note: the signature is purposely loose on the number of elements loaded. This port makes no
/// assumption about memory or computational limits, keeping it technology-agnostic. In practice,
/// a concrete implementation may need a limit, page size, or similar filter to avoid memory
/// overflow; such constraints should be expressed directly in the concrete `TDataQuery`
/// implementation and handled by the concrete adapter, not in this generic interface.
///
/// @param <TData>      the type of data to be loaded
/// @param <TDataQuery> the type of query used to load the data
public interface IDataLoader<TData, TDataQuery extends IDataQuery> {

    /// Loads the data matching the given query.
    ///
    /// @param query the query describing which data to load
    /// @return the data matching the query; an empty list if nothing matches, never `null`
    List<TData> load(TDataQuery query);
}
