package com.yogistudio.molkkyboard.di

import androidx.lifecycle.ViewModel
import com.yogistudio.molkkyboard.core.data.AppInfo
import com.yogistudio.molkkyboard.platform.iosBuildInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import kotlin.reflect.KClass

@ContributesTo(AppScope::class)
interface IosAppModule {
    /** Signature des sauvegardes (« Molkky Board 1.1.0 »), comme sur Android. */
    @Provides
    fun appInfo(): AppInfo = AppInfo { "Molkky Board ${iosBuildInfo.versionName}" }
}

/** Crée les ViewModels contribués par les modules (`@ViewModelKey` ou fabrique assistée). */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class IosViewModelFactory(
    override val viewModelProviders: Map<KClass<out ViewModel>, () -> ViewModel>,
    override val assistedFactoryProviders: Map<KClass<out ViewModel>, () -> ViewModelAssistedFactory>,
    override val manualAssistedFactoryProviders:
        Map<KClass<out ManualViewModelAssistedFactory>, () -> ManualViewModelAssistedFactory>,
) : MetroViewModelFactory()
