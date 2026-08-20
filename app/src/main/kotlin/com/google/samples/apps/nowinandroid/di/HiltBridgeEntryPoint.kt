/*
 * Copyright 2025 The Android Open Source Project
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

package com.google.samples.apps.nowinandroid.di

import androidx.datastore.core.DataStore
import com.google.samples.apps.nowinandroid.core.datastore.UserPreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hands Hilt-owned singletons to [AppGraph] as bound instances.
 *
 * Metro's Hilt interop reads Hilt's annotations at compile time and builds its own graph; it does
 * not delegate to Hilt's live component. Anything reachable from both graphs would therefore be
 * instantiated twice — fatal for stateful singletons such as the `user_preferences` DataStore,
 * which throws "There are multiple DataStores active for the same file".
 *
 * So Hilt stays the owner of the data layer: whatever a Metro-native ViewModel needs is pulled from
 * Hilt's component through here, and the corresponding Hilt module is excluded from [AppGraph] so
 * Metro cannot re-derive it. Add to this interface as more features migrate.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface HiltBridgeEntryPoint {
    fun dataStore(): DataStore<UserPreferences>
}
