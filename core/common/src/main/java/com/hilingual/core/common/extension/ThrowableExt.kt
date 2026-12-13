/*
 * Copyright 2026 The Hilingual Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hilingual.core.common.extension

import com.hilingual.core.common.model.LoadErrorHandleAction
import retrofit2.HttpException

fun Throwable.isHttpNotFound(): Boolean = this is HttpException && code() == 404

fun Throwable.httpErrorDetailOrNull(): String? = (this as? HttpException)?.let { exception ->
    val errorBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
    "httpCode=${exception.code()}, errorBody=$errorBody"
}

fun Throwable.toLoadErrorHandleAction(defaultAction: LoadErrorHandleAction): LoadErrorHandleAction =
    if (isHttpNotFound()) LoadErrorHandleAction.NotFound else defaultAction
