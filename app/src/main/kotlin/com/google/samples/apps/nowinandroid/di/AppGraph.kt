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

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import com.google.samples.apps.nowinandroid.core.datastore.UserPreferences
import com.google.samples.apps.nowinandroid.core.datastore.di.DataStoreModule
import com.google.samples.apps.nowinandroid.sync.workers.HiltWorkerFactoryEntryPoint
import com.google.samples.apps.nowinandroid.sync.workers.SyncWorker_HiltModule
import dagger.hilt.android.flags.FragmentGetContextFix
import dagger.hilt.android.flags.HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint
import dagger.hilt.android.internal.managers.ServiceComponentManager
import dagger.hilt.android.internal.modules.ApplicationContextModule
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import javax.inject.Singleton

@DependencyGraph(
    scope = Singleton::class,
    excludes = [
        // Hilt's own source of Application/@ApplicationContext Context. AppGraph receives the
        // Application through its factory and re-provides both below, so including this module
        // would duplicate those bindings.
        ApplicationContextModule::class,
        // Plumbing for the `disableFragmentGetContextFix` compatibility flag, which only the
        // FragmentComponent reads. Nothing here injects into a Fragment and Metro has no
        // equivalent component to host it.
        FragmentGetContextFix.FragmentGetContextFixEntryPoint::class,
        HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule::class,
        // Builder entry points for Hilt subcomponents. Activities and Services are still
        // @AndroidEntryPoint, so their component managers must keep resolving against Hilt's own
        // component hierarchy — Metro cannot stand in for it.
        HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint::class,
        ServiceComponentManager.ServiceComponentBuilderEntryPoint::class,
        // WorkManager stays entirely on the Hilt side. hilt-work's WorkerFactoryModule is
        // package-private so Metro cannot read its HiltWorkerFactory provider, and SyncWorker's
        // @Assisted Context/WorkerParameters have no Metro binding. DelegatingWorker already
        // resolves the factory at runtime via EntryPointAccessors against Hilt's own component.
        HiltWorkerFactoryEntryPoint::class,
        SyncWorker_HiltModule::class,
        // Hilt owns the data layer. Metro's interop would otherwise re-derive these modules into a
        // second set of singletons — the DataStore one then fails at runtime with "There are
        // multiple DataStores active for the same file". What Metro needs is handed over as bound
        // instances via HiltBridgeEntryPoint instead.
        DataStoreModule::class,
    ],
)
@Singleton
interface AppGraph : MetroAppComponentProviders {

    @Provides
    fun provideContext(application: Application): Context = application

    @Provides
    @ApplicationContext
    fun provideApplicationContext(application: Application): Context = application

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(
            @Provides application: Application,
            @Provides dataStore: DataStore<UserPreferences>,
        ): AppGraph
    }
}
