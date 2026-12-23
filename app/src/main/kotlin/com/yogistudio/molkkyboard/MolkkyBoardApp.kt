package com.yogistudio.molkkyboard

import android.app.Application
import com.yogistudio.molkkyboard.core.data.di.AppGraphOwner
import com.yogistudio.molkkyboard.di.AppGraph
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import timber.log.Timber

class MolkkyBoardApp :
    Application(),
    AppGraphOwner {
    /** Graphe de dépendances de l'app (Metro), créé au premier usage avec le contexte de l'application. */
    val graph: AppGraph by lazy { createGraphFactory<AppGraph.Factory>().create(this) }

    override val appGraph: Any get() = graph

    /** Portée de l'application : vit aussi longtemps que le processus. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // Le dernier plantage est gardé sur le téléphone ; l'envoyer reste un choix de l'utilisateur.
        graph.crashReports.install()
        // Aucun arbre en release : aucun log n'est émis.
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        // Le chargement démarre ici, en parallèle de l'intro, et ne dépend jamais de l'animation.
        graph.startupLoader.start()
        graph.ongoingGameNotifier.start(appScope)
    }
}
